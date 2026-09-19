package com.hrushi.Telemetry.Analyser.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

@ConfigurationProperties(prefix = "collector")
public class Collectorproperties {
    private String sourceHost;
    private Duration fixedRate=Duration.ofSeconds(5);
    private Duration retention=Duration.ofMinutes(30);

    public Duration getRetention() {
        return retention;
    }

    public void setRetention(Duration retention) {
        this.retention = retention;
    }

    public static  class SystemProps{
        private boolean cpuEnabled=true;
        private  boolean memoryEnabled=true;
        private Duration cpuPeriod=Duration.ofSeconds(5);
        private  Duration memoryPeriod=Duration.ofSeconds(5);

        public boolean isCpuEnabled() {
            return cpuEnabled;
        }

        public boolean isMemoryEnabled() {
            return memoryEnabled;
        }

        public Duration getCpuPeriod() {
            return cpuPeriod;
        }

        public Duration getMemoryPeriod() {
            return memoryPeriod;
        }

        public void setCpuEnabled(boolean cpuEnabled) {
            this.cpuEnabled = cpuEnabled;
        }

        public void setMemoryEnabled(boolean memoryEnabled) {
            this.memoryEnabled = memoryEnabled;
        }

        public void setCpuPeriod(Duration cpuPeriod) {
            this.cpuPeriod = cpuPeriod;
        }

        public void setMemoryPeriod(Duration memoryPeriod) {
            this.memoryPeriod = memoryPeriod;
        }
    }
    public static class HttpLatencyTarget{
        private String target;
        private String url;
        private Duration timeout=Duration.ofSeconds(5);
        private  int retries=0;

        public String getTarget() {
            return target;
        }

        public String getUrl() {
            return url;
        }

        public Duration getTimeout() {
            return timeout;
        }

        public int getRetries() {
            return retries;
        }

        public void setTarget(String target) {
            this.target = target;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }

        public void setRetries(int retries) {
            this.retries = retries;
        }
    }

    public static class LatencyProps{
        private boolean httpEnabled=false;
        private  Duration httpPeriod=Duration.ofSeconds(10);
        private List<HttpLatencyTarget> httpTargets=List.of();

        public boolean isHttpEnabled() {
            return httpEnabled;
        }

        public void setHttpEnabled(boolean httpEnabled) {
            this.httpEnabled = httpEnabled;
        }

        public List<HttpLatencyTarget> getHttpTargets() {
            return httpTargets;
        }

        public void setHttpTargets(List<HttpLatencyTarget> httpTargets) {
            this.httpTargets = httpTargets;
        }

        public Duration getHttpPeriod() {
            return httpPeriod;
        }

        public void setHttpPeriod(Duration httpPeriod) {
            this.httpPeriod = httpPeriod;
        }
    }
    private  SystemProps system=new SystemProps();
    private  LatencyProps latency= new LatencyProps();

    public String getSourceHost() {
        return sourceHost;
    }

    public LatencyProps getLatency() {
        return latency;
    }

    public void setLatency(LatencyProps latency) {
        this.latency = latency;
    }

    public SystemProps getSystem() {
        return system;
    }

    public void setSystem(SystemProps system) {
        this.system = system;
    }

    public Duration getFixedRate() {
        return fixedRate;
    }

    public void setFixedRate(Duration fixedRate) {
        this.fixedRate = fixedRate;
    }

    public void setSourceHost(String sourceHost) {
        this.sourceHost = sourceHost;
    }
}
