package com.teamjjang.risk;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class RiskController {
    private final RiskService risk;
    private final RescueService rescue;
    public RiskController(RiskService risk, RescueService rescue) { this.risk = risk; this.rescue = rescue; }
    @GetMapping("/risk-history")
    public List<RiskDtos.HistoryItem> history(@PathVariable Long projectId) { return risk.history(projectId); }
    @GetMapping("/signals")
    public List<RiskDtos.Signal> signals(@PathVariable Long projectId) { return risk.signals(projectId); }
    @GetMapping("/rescue")
    public RiskDtos.Rescue rescue(@PathVariable Long projectId) { return rescue.find(projectId); }
    @PostMapping("/rescue/apply")
    public RiskDtos.Applied apply(@PathVariable Long projectId, @Valid @RequestBody RiskDtos.Apply input) {
        return rescue.apply(projectId, input.optionId());
    }
}
