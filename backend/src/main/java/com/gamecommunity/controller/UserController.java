package com.gamecommunity.controller;

import com.gamecommunity.common.PageResult;
import com.gamecommunity.common.Result;
import com.gamecommunity.dto.PasswordRequest;
import com.gamecommunity.dto.ProfileRequest;
import com.gamecommunity.entity.Comment;
import com.gamecommunity.entity.Guide;
import com.gamecommunity.entity.Post;
import com.gamecommunity.service.AuthService;
import com.gamecommunity.service.UserCenterService;
import com.gamecommunity.vo.FavoriteItemVO;
import com.gamecommunity.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;
    private final UserCenterService userCenterService;

    @GetMapping("/profile")
    public Result<UserVO> profile() {
        return Result.ok(authService.me());
    }

    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@Valid @RequestBody ProfileRequest request) {
        return Result.ok(authService.updateProfile(request));
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordRequest request) {
        authService.changePassword(request);
        return Result.ok();
    }

    @GetMapping("/stats")
    public Result<Map<String, Long>> stats() {
        return Result.ok(userCenterService.stats());
    }

    @GetMapping("/guides")
    public Result<PageResult<Guide>> guides(@RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(userCenterService.myGuides(status, page, size));
    }

    @GetMapping("/posts")
    public Result<PageResult<Post>> posts(@RequestParam(required = false) Integer status,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return Result.ok(userCenterService.myPosts(status, page, size));
    }

    @GetMapping("/comments")
    public Result<PageResult<Comment>> comments(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size) {
        return Result.ok(userCenterService.myComments(page, size));
    }

    @GetMapping("/favorites")
    public Result<PageResult<FavoriteItemVO>> favorites(@RequestParam(defaultValue = "1") long page,
                                                        @RequestParam(defaultValue = "10") long size) {
        return Result.ok(userCenterService.myFavorites(page, size));
    }

    @GetMapping("/likes")
    public Result<PageResult<FavoriteItemVO>> likes(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size) {
        return Result.ok(userCenterService.myLikes(page, size));
    }
}
