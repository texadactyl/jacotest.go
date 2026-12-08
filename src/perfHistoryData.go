package main

type PerfDataRow struct {
	DateUTC      string
	ElapsedMsecs float64
	AllocatedMb  int64
}
