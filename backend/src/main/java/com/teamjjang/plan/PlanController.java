package com.teamjjang.plan;

import com.teamjjang.auth.LoginInterceptor;
import com.teamjjang.project.ProjectDtos;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
public class PlanController {
    private final PlanService service;
    public PlanController(PlanService service) { this.service = service; }
    @PostMapping("/setup")
    public ResponseEntity<ProjectDtos.View> setup(@Valid @RequestBody PlanDtos.Setup input, @RequestAttribute(LoginInterceptor.USER_ID) Long userId) {
        var result = service.setup(input, userId);
        return ResponseEntity.created(URI.create("/api/projects/" + result.id())).body(result);
    }
    @PostMapping("/{projectId}/plan")
    public PlanDtos.Overview generate(@PathVariable Long projectId) { return service.generate(projectId); }
    @GetMapping("/{projectId}/overview")
    public PlanDtos.Overview overview(@PathVariable Long projectId) { return service.overview(projectId); }
    @GetMapping("/{projectId}/today")
    public List<PlanDtos.TodayTask> today(@PathVariable Long projectId) { return service.today(projectId); }
}
