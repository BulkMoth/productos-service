package com.parcial_unidad1.productos_service.controller;

import java.util.Collections;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.logs.AWSLogs;
import com.amazonaws.services.logs.AWSLogsClientBuilder;
import com.amazonaws.services.logs.model.CreateLogGroupRequest;
import com.amazonaws.services.logs.model.CreateLogStreamRequest;
import com.amazonaws.services.logs.model.InputLogEvent;
import com.amazonaws.services.logs.model.PutLogEventsRequest;
import com.amazonaws.services.logs.model.ResourceAlreadyExistsException;

@Service
public class CloudWatchService {

    public void enviarLog(String mensaje) {
        AWSLogs awsLogs = AWSLogsClientBuilder.standard()
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration("http://localhost:4566", "us-east-1"))
                .withCredentials(new AWSStaticCredentialsProvider(new BasicAWSCredentials("test", "test")))
                .build();

        String logGroupName = "producto-log-group";
        
        // Intentar crear el grupo de logs si no existe
        try {
            awsLogs.createLogGroup(new CreateLogGroupRequest(logGroupName));
        } catch (ResourceAlreadyExistsException e) {
            // Ya existe, no hay problema
        }

        // Le cambiamos el prefijo a "producto-" para identificarlo
        String streamName = "producto-" + UUID.randomUUID().toString().substring(0, 8);
        
        awsLogs.createLogStream(new CreateLogStreamRequest(logGroupName, streamName));

        InputLogEvent evento = new InputLogEvent()
                .withMessage(mensaje)
                .withTimestamp(System.currentTimeMillis());

        PutLogEventsRequest request = new PutLogEventsRequest()
                .withLogGroupName(logGroupName)
                .withLogStreamName(streamName)
                .withLogEvents(Collections.singletonList(evento));

        awsLogs.putLogEvents(request);
    }
}