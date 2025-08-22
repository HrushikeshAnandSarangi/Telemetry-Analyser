package com.hrushi.Telemetry.Analyser.collector.system;

import com.hrushi.Telemetry.Analyser.collector.Collector;
import com.hrushi.Telemetry.Analyser.collector.support.HostResolver;
import com.hrushi.Telemetry.Analyser.config.Collectorproperties;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.sun.management.OperatingSystemMXBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;



@ConditionalOnProperty(prefix = "collector.system",name = "cpuEnabled",havingValue = "true",matchIfMissing = true)
public class CpuCollector implements Collector {
    private Collectorproperties props;
    private OperatingSystemMXBean osBean;
    private String host;

    public void cpuCollector (Collectorproperties props){
        this.props=props;
        this.osBean=(OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        this.host= HostResolver.resolve(props);


    }

    public CpuCollector(Collectorproperties props, OperatingSystemMXBean osBean, String host) {
        this.props = props;
        this.osBean = osBean;
        this.host = host;
    }

    @Override
    public String name(){ return  "system.cpu";}

    @Override
    public Duration period(){return  props.getSystem().getCpuPeriod();}

    @Override
    public List<TelemetryPoint> collect(){
        double load01=osBean.getSystemCpuLoad();
        double pct=load01<0 ? -1:(load01*100.0);
        return List.of(new TelemetryPoint(
                Instant.now(),
                "cpu.utilization",
                pct,
                host,
                Map.of("host",host)
        ));
    }
}
