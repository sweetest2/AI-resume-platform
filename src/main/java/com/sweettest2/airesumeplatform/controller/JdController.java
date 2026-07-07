package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.common.result.Result;
import com.sweettest2.airesumeplatform.entity.JobDescription;
import com.sweettest2.airesumeplatform.service.JdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "岗位JD管理")
@RestController
@RequestMapping("/api/jd")
@RequiredArgsConstructor
public class JdController {

    private final JdService jdService;

    @Operation(summary = "创建JD")
    @PostMapping
    public Result<JobDescription> create(@RequestAttribute Long userId, @RequestBody JdRequest req) {
        return Result.success(jdService.createJd(userId, req.getJobTitle(), req.getCompanyName(), req.getContent()));
    }

    @Operation(summary = "获取JD详情")
    @GetMapping("/{id}")
    public Result<JobDescription> getJd(@PathVariable Long id) {
        return Result.success(jdService.getJdById(id));
    }

    @Operation(summary = "获取我的JD列表")
    @GetMapping("/my")
    public Result<List<JobDescription>> myJds(@RequestAttribute Long userId) {
        return Result.success(jdService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<JobDescription>()
                        .eq(JobDescription::getUserId, userId)
                        .orderByDesc(JobDescription::getCreateTime)));
    }

    @Operation(summary = "AI解析JD")
    @PostMapping("/{id}/parse")
    public Result<String> parse(@PathVariable Long id) {
        return Result.success(jdService.parseJd(id));
    }

    @Operation(summary = "更新JD")
    @PutMapping("/{id}")
    public Result<JobDescription> update(@PathVariable Long id,
                                          @RequestAttribute Long userId,
                                          @RequestBody JdRequest req) {
        JobDescription jd = jdService.getById(id);
        if (jd == null || !jd.getUserId().equals(userId)) {
            return Result.fail("JD不存在");
        }
        jd.setJobTitle(req.getJobTitle());
        jd.setCompanyName(req.getCompanyName());
        jd.setContent(req.getContent());
        jdService.updateById(jd);
        return Result.success(jd);
    }

    @Operation(summary = "删除JD")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute Long userId) {
        JobDescription jd = jdService.getById(id);
        if (jd != null && jd.getUserId().equals(userId)) {
            jdService.removeById(id);
        }
        return Result.success();
    }

    @Data
    public static class JdRequest {
        private String jobTitle;
        private String companyName;
        private String content;
    }
}
