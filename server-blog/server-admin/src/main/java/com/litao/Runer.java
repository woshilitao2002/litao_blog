package com.litao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class Runer implements ApplicationRunner {
    private final Environment env;
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Server port: {}", env.getProperty("server.port"));

    }
}
