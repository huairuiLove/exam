package cn.edu.sdu.java.server.controllers;

import cn.edu.sdu.java.server.payload.request.DataRequest;
import cn.edu.sdu.java.server.payload.response.DataResponse;
import cn.edu.sdu.java.server.services.ConsumptionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/consumption")
public class ConsumptionController {
    private final ConsumptionService consumptionService;

    public ConsumptionController(ConsumptionService consumptionService) {
        this.consumptionService = consumptionService;
    }

    @PostMapping("/getConsumptionList")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT') or hasRole('TEACHER')")
    public DataResponse getConsumptionList(@Valid @RequestBody DataRequest dataRequest) {
        return consumptionService.getConsumptionList(dataRequest);
    }

    @PostMapping("/consumptionSave")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public DataResponse consumptionSave(@Valid @RequestBody DataRequest dataRequest) {
        return consumptionService.consumptionSave(dataRequest);
    }

    @PostMapping("/consumptionDelete")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STUDENT')")
    public DataResponse consumptionDelete(@Valid @RequestBody DataRequest dataRequest) {
        return consumptionService.consumptionDelete(dataRequest);
    }
}
