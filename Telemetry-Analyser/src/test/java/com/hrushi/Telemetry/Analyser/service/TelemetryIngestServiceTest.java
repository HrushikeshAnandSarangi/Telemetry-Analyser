package com.hrushi.Telemetry.Analyser.service;

import com.hrushi.Telemetry.Analyser.grpc.Point;
import com.hrushi.Telemetry.Analyser.grpc.PushRequest;
import com.hrushi.Telemetry.Analyser.grpc.PushResponse;
import com.hrushi.Telemetry.Analyser.grpc.TelemetryIngestService;
import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class TelemetryIngestServiceTest {

    @Test
    @SuppressWarnings("unchecked")
    void pushSavesPointsAndReportsCount() {
        TelemetryService telemetry = mock(TelemetryService.class);
        StreamObserver<PushResponse> observer = mock(StreamObserver.class);
        PushRequest request = PushRequest.newBuilder()
                .addPoints(Point.newBuilder().setTsEpochMs(1000).setMetric("cpu.utilization").setValue(5).setSource("agent-1").putLabels("k", "v"))
                .build();

        new TelemetryIngestService(telemetry).push(request, observer);

        ArgumentCaptor<List<TelemetryPoint>> captor = ArgumentCaptor.forClass(List.class);
        verify(telemetry).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().get(0).source()).isEqualTo("agent-1");
        assertThat(captor.getValue().get(0).ts().toEpochMilli()).isEqualTo(1000);
        ArgumentCaptor<PushResponse> resp = ArgumentCaptor.forClass(PushResponse.class);
        verify(observer).onNext(resp.capture());
        assertThat(resp.getValue().getAccepted()).isEqualTo(1);
        verify(observer).onCompleted();
    }
}
