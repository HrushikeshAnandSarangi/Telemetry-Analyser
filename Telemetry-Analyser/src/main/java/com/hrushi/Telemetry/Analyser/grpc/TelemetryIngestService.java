package com.hrushi.Telemetry.Analyser.grpc;

import com.hrushi.Telemetry.Analyser.model.TelemetryPoint;
import com.hrushi.Telemetry.Analyser.service.TelemetryService;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TelemetryIngestService extends TelemetryIngestGrpc.TelemetryIngestImplBase {
    private final TelemetryService telemetryService;

    public TelemetryIngestService(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @Override
    public void push(PushRequest request, StreamObserver<PushResponse> responseObserver) {
        List<TelemetryPoint> points = request.getPointsList().stream()
                .map(p -> new TelemetryPoint(
                        Instant.ofEpochMilli(p.getTsEpochMs()),
                        p.getMetric(),
                        p.getValue(),
                        p.getSource(),
                        p.getLabelsMap()))
                .toList();
        telemetryService.saveAll(points);
        responseObserver.onNext(PushResponse.newBuilder().setAccepted(points.size()).build());
        responseObserver.onCompleted();
    }
}
