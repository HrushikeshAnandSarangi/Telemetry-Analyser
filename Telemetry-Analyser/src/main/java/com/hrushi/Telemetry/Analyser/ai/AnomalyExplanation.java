package com.hrushi.Telemetry.Analyser.ai;

import java.util.List;

public record AnomalyExplanation(String summary, List<String> likelyCauses) {
}
