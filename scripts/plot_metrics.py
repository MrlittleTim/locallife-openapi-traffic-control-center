#!/usr/bin/env python3
import argparse
import math
import os
import sys

import pandas as pd
import matplotlib.pyplot as plt


def compute_capacity(ts_series, ramp_ms=20*60*1000, init_qps=500.0, target_qps=2000.0):
    if len(ts_series) == 0:
        return []
    t0 = ts_series.iloc[0]
    caps = []
    for t in ts_series:
        x = max(0.0, min(1.0, (t - t0) / ramp_ms))
        caps.append(init_qps + (target_qps - init_qps) * x)
    return caps


def compute_qps_from_cumulative(ts_series, cum_series):
    qps = [0.0]
    for i in range(1, len(cum_series)):
        dt_ms = max(1, ts_series.iloc[i] - ts_series.iloc[i - 1])
        dv = max(0, cum_series.iloc[i] - cum_series.iloc[i - 1])
        qps.append(dv * 1000.0 / dt_ms)
    return qps


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--csv', default='./build/metrics.csv', help='metrics csv path')
    parser.add_argument('--out', default='./build/report.png', help='output png path')
    args = parser.parse_args()

    df = pd.read_csv(args.csv)

    # build relative time axis (seconds since first sample)
    if 'ts' not in df.columns or len(df['ts']) == 0:
        raise SystemExit('csv missing ts column or empty')
    t0 = float(df['ts'].iloc[0])
    df['tsec'] = (df['ts'] - t0) / 1000.0

    # optional smoothing for qps
    df['succQps'] = compute_qps_from_cumulative(df['ts'], df['succ'])
    df['failQps'] = compute_qps_from_cumulative(df['ts'], df['fail'])
    df['capacityQps'] = compute_capacity(df['ts'])

    fig, axs = plt.subplots(3, 1, figsize=(12, 12), sharex=True)

    # Throughput and rates (use twin y-axis for capacity to avoid squashing r/succ)
    left_max = max(float(df['r'].max()), float(pd.Series(df['succQps']).max()))
    left_ylim = max(10.0, left_max * 1.2)
    axs[0].plot(df['tsec'], df['r'], label='r (controller set)', linewidth=2.2, color='#1f77b4', zorder=3)
    axs[0].plot(df['tsec'], df['succQps'], label='throughput (succ qps)', linewidth=1.4, color='#2ca02c', zorder=2)
    axs[0].set_ylim(0, left_ylim)
    axs[0].set_ylabel('QPS (r, succ)')

    ax0r = axs[0].twinx()
    cap_line, = ax0r.plot(df['tsec'], df['capacityQps'], label='capacity (3rd)', linewidth=1.0, linestyle='--', color='#ff7f0e', alpha=0.6, zorder=1)
    ax0r.set_ylabel('QPS (capacity)')

    # combine legends from both axes
    h1, l1 = axs[0].get_legend_handles_labels()
    h2, l2 = [cap_line], ['capacity (3rd)']
    axs[0].legend(h1 + h2, l1 + l2, loc='upper left')
    axs[0].set_xlabel('time (s)')

    # Latency percentiles
    axs[1].plot(df['tsec'], df['p50'], label='p50')
    axs[1].plot(df['tsec'], df['p95'], label='p95')
    axs[1].plot(df['tsec'], df['p99'], label='p99')
    axs[1].set_ylabel('Latency (ms)')
    axs[1].set_xlabel('time (s)')
    axs[1].legend()

    # Error rate subplot (%): overall cumulative/instant and remote cumulative/instant if present
    plotted_any = False
    if 'errRate' in df.columns:
        df['errRatePct'] = df['errRate'] * 100.0
        axs[2].plot(df['tsec'], df['errRatePct'], label='overall err (cum %)', linewidth=1.1, color='#d62728', alpha=0.5)
        dSucc = pd.Series([0] + [max(0, df['succ'].iloc[i] - df['succ'].iloc[i-1]) for i in range(1, len(df))])
        dFail = pd.Series([0] + [max(0, df['fail'].iloc[i] - df['fail'].iloc[i-1]) for i in range(1, len(df))])
        dTot = (dSucc + dFail).replace(0, 1)
        df['errRateInstPct'] = (dFail * 100.0 / dTot).clip(0, 100)
        axs[2].plot(df['tsec'], df['errRateInstPct'], label='overall err (inst %)', linewidth=0.9, color='#9467bd', alpha=0.5)
        plotted_any = True
    # Remote error rates
    if 'remoteErrRate' in df.columns and 'remoteFail' in df.columns:
        df['remoteErrRatePct'] = df['remoteErrRate'] * 100.0
        axs[2].plot(df['tsec'], df['remoteErrRatePct'], label='remote err (cum %)', linewidth=1.4, color='#e377c2')
        dSucc = pd.Series([0] + [max(0, df['succ'].iloc[i] - df['succ'].iloc[i-1]) for i in range(1, len(df))])
        dRemoteFail = pd.Series([0] + [max(0, df['remoteFail'].iloc[i] - df['remoteFail'].iloc[i-1]) for i in range(1, len(df))])
        dTotRemote = (dSucc + dRemoteFail).replace(0, 1)
        df['remoteErrInstPct'] = (dRemoteFail * 100.0 / dTotRemote).clip(0, 100)
        axs[2].plot(df['tsec'], df['remoteErrInstPct'], label='remote err (inst %)', linewidth=1.2, color='#8c564b')
        plotted_any = True
    axs[2].set_ylabel('Error Rate (%)' if plotted_any else 'Error Rate (ratio)')
    axs[2].set_xlabel('time (s)')
    axs[2].legend()

    plt.tight_layout()
    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    plt.savefig(args.out)
    print(f'Written: {args.out}')


if __name__ == '__main__':
    main()


