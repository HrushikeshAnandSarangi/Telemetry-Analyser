package com.hrushi.Telemetry.Analyser.collector.support;

public class Stopwatch {
    private final long start=System.nanoTime();
    public long elapsedMillis(){
        return (System.nanoTime()-start)/1000000L;
    }
}
