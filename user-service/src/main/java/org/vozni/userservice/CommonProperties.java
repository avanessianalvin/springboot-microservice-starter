package org.vozni.userservice;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@RefreshScope // tells Spring: recreate this bean whenever /actuator/refresh is called.
@Component
@Data
public class CommonProperties {

    @Value("${appname}")
    private String appName;

}
