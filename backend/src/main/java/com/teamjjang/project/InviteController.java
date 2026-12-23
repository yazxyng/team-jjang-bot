package com.teamjjang.project;

import com.teamjjang.auth.LoginInterceptor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InviteController {
    private final InviteService service;
    public InviteController(InviteService service) { this.service = service; }
    /** 초대 코드를 돌려준다. 없으면 처음 한 번 만든다. */
    @PostMapping("/projects/{projectId}/invite")
    public InviteService.Code code(@PathVariable Long projectId) { return service.code(projectId); }
    @GetMapping("/invites/{code}")
    public InviteService.Preview preview(@PathVariable String code) { return service.preview(code); }
    @PostMapping("/invites/{code}")
    public ProjectDtos.View join(@PathVariable String code, @RequestAttribute(LoginInterceptor.USER_ID) Long userId) {
        return service.join(code, userId);
    }
}
