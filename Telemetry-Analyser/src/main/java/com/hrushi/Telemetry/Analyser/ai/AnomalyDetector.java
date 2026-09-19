package com.hrushi.Telemetry.Analyser.ai;

import com.hrushi.Telemetry.Analyser.model.TelemetryData;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Rolling z-score detector. Deterministic on purpose: the model explains what this flags,
 * it never decides what is anomalous.
 */
@Component
public class AnomalyDetector {
    static final int MIN_BASELINE = 10;
    static final int MAX_BASELINE = 60;

    /**
     * @param chronological readings of a single metric, oldest first
     * @param zThreshold    absolute z-score at or above which a reading is flagged
     */
    public List<Anomaly> detect(List<TelemetryData> chronological, double zThreshold) {
        // Negative values are failure sentinels, not measurements.
        List<TelemetryData> rows = chronological.stream().filter(r -> r.getMetricValue() >= 0).toList();
        List<Anomaly> out = new ArrayList<>();
        for (int i = MIN_BASELINE; i < rows.size(); i++) {
            int from = Math.max(0, i - MAX_BASELINE);
            double mean = 0;
            for (int j = from; j < i; j++) {
                mean += rows.get(j).getMetricValue();
            }
            mean /= (i - from);
            double variance = 0;
            for (int j = from; j < i; j++) {
                double d = rows.get(j).getMetricValue() - mean;
                variance += d * d;
            }
            double std = Math.sqrt(variance / (i - from));
            if (std == 0) {
                continue;
            }
            TelemetryData row = rows.get(i);
            double z = (row.getMetricValue() - mean) / std;
            if (Math.abs(z) >= zThreshold) {
                out.add(new Anomaly(row.getTimestamp(), row.getMetricType(), row.getHostname(),
                        row.getMetricValue(), mean, z));
            }
        }
        return out;
    }
}
