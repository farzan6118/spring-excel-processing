package com.github.farzan6118.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.file.storage")
public class FileStorageProperties {

    private Path location = Paths.get("./file-management/uploads");
}