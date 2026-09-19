package com.hrushi.Telemetry.Analyser.ai;

import java.util.List;

/** What the app needs from an AI backend. Kept small so tests can swap in a stub. */
public interface AiAssistant {

    /** Answer a free-form question about the stored metrics. */
    String ask(String question);

    /** Explain anomalies that were already detected. */
    AnomalyExplanation explain(List<Anomaly> anomalies);

    /** Write a short health report from pre-aggregated stats text. */
    String summarize(String statsText);
}
