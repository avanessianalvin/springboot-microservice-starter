package com.vozni.userservice.controller;

import com.vozni.userservice.CommonProperties;
import lombok.AllArgsConstructor;
import org.springframework.cloud.endpoint.RefreshEndpoint;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

//@RefreshScope // tells Spring: recreate this bean whenever /actuator/refresh is called.
@RequestMapping("/properties")
@RestController
@AllArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class PropertiesController {

    private CommonProperties commonProperties;
    private RefreshEndpoint refreshEndpoint;

    private ConfigurableEnvironment environment;

    @GetMapping("/appname")
    public String getAppName() {
        return commonProperties.getAppName();
    }

    /**
     * Refreshes app configs in config-server
     * same as POST http://localhost:8081/actuator/refresh
     * that is a POST request and here is easily triggered
     * by a GET
     * @return
     */
    @GetMapping("/refresh-endpoint")
    public String refreshEndpoint(){
        Collection<String> refresh = refreshEndpoint.refresh();
        return "Endpoint Refreshed\n" + refresh;
    }

    @GetMapping("/all-props")
    public Map<?, ?> getAllProps() {
        Map<Object, Object> map = new LinkedHashMap<>();
        for (PropertySource<?> propertySource : environment.getPropertySources()) {
            System.out.println("");
            System.out.println("Source: " + propertySource.getName());
            if (propertySource.getSource() instanceof java.util.Map m) {
                m.forEach((k,v) -> System.out.println(k + ":" + v));
                m.forEach((k,v) -> map.put(k.toString(), v.toString()));
            }
        }
        return map;
    }


}
