package scrap.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scrap.project.dto.CollectorLoginRequest;
import scrap.project.dto.LoginResponse;
import scrap.project.model.Collector;
import scrap.project.service.CollectorService;

@RestController
@RequestMapping("/api/collectors")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000"}) // allow both ports
public class CollectorController {

    @Autowired
    private CollectorService collectorService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody CollectorLoginRequest request) {
        Collector collector = collectorService.login(request.getEmail(), request.getPassword());
        if (collector != null) {
            return new LoginResponse(true, collector.getId(), "Login successful");
        } else {
            return new LoginResponse(false, null, "Incorrect email or password");
        }
    }
}
