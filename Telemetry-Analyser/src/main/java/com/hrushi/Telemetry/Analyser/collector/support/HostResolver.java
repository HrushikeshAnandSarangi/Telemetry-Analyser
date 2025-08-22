package com.hrushi.Telemetry.Analyser.collector.support;

import com.hrushi.Telemetry.Analyser.config.Collectorproperties;

import java.net.InetAddress;

public class HostResolver {
    public  static String resolve(Collectorproperties props){
        if(props.getSourceHost()!=null && !props.getSourceHost().isBlank()){
            return  props.getSourceHost();
        }
        try{
            return InetAddress.getLocalHost().getHostName();
        }catch (Exception e){return "unknow";}
    }
}
