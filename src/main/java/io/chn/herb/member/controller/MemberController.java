package io.chn.herb.member.controller;

import cn.hutool.db.Page;
import io.chn.herb.common.PageResult;
import io.chn.herb.common.Result;
import io.chn.herb.member.po.PointRecord;
import io.chn.herb.member.service.MemberService;
import io.chn.herb.member.vo.MemberVO;
import io.chn.herb.member.vo.SignResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/info")
    public Result<MemberVO> info() {
        return Result.success(memberService.info());
    }

    @PostMapping("/sign")
    public Result<SignResultVO> sign() {
        return Result.success(memberService.sign());
    }

    @GetMapping("/points/records")
    public Result<PageResult<PointRecord>> records(@RequestParam(defaultValue = "1") long page,
                                                   @RequestParam(defaultValue = "20") long size) {
        return Result.success(memberService.records(page, size));
    }
}
