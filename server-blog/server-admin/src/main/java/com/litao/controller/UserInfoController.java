package com.litao.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.litao.Result;
import com.litao.context.BaseContext;
import com.litao.dto.UserDto;

import com.litao.dto.UserPasswordEditDto;
import com.litao.entity.User;
import com.litao.exception.GetUserInfoException;
import com.litao.exception.MinioConnectException;
import com.litao.exception.UsernameIsExistException;
import com.litao.service.UserInfoService;
import com.litao.utils.JwtUtils;
import com.litao.utils.MinioUtil;
import com.litao.utils.PasswordUtil;

import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserInfoController {
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private MinioUtil minioUtil;
    //刷新token
    @GetMapping("/refresh/{refreshTokens}")
    public Result refreshToken(@PathVariable("refreshTokens") String refreshTokens) {
        if(refreshTokens==null||"".equals(refreshTokens)){
            return Result.error(401,"用户认证信息过期1");
        }

        String refreshToken = refreshTokens;
        log.info("RefreshToken: {}", refreshToken);

        Claims claims;
        try {
            claims = JwtUtils.parseRefreshToken(refreshToken);
        } catch (Exception e) {
            log.error("刷新token解析失败: {}", e.getMessage());
            return Result.error(401, "用户认证信息过期2");
        }

        // 生成新 token
        Map<String, Object> map = new HashMap<>();
        map.put("userId", claims.get("userId"));
        String token = JwtUtils.generateAccessToken(map);
        String newRefreshToken = JwtUtils.generateRefreshToken(map);

        return Result.sccuess("刷新成功")
                .put("token", token)
                .put("refreshToken", newRefreshToken);
    }
    //根据id获取当前用户信息
    @GetMapping("/info")
    public Result getUserInfo()
    {

        Integer userId = BaseContext.getUserId();
        User userInfo = userInfoService.getById(userId);
        userInfo.setPassword(null);
        if(userInfo == null)
        {
            return Result.error("查询失败");
        }
        return Result.sccuess(userInfo);
    }


    //查询用户列表
    @GetMapping("/getlist")
    public Result getUserLisr(UserDto userDto){

        //实例化分页工具
        IPage<User> page = new Page<>(userDto.getPageNum(),userDto.getPageSize());
        //实例化条件构造器
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if(ObjectUtils.isNotNull(userDto.getUsername()))
        {
            queryWrapper.like("username",userDto.getUsername());
        }
        if(ObjectUtils.isNotNull(userDto.getRole()))
        {
            queryWrapper.eq("role",userDto.getRole());
        }
//        queryWrapper.eq("del_flag","0");
        //调用page方法
        IPage<User> page1 = userInfoService.page(page, queryWrapper);
        page1.getRecords().forEach(item->{
            item.setPassword(null);
        });
        return Result.sccuess(page1);
    }
    //根据id查询用户
    @GetMapping("/{id}")
    public Result getUserById(@PathVariable("id") Integer id){
            if(ObjectUtils.isNull(id))
            {
                throw new GetUserInfoException("获取信息异常,请联系管理员");
            }
        User user = userInfoService.getById(id);
            if(user == null)
            {
                throw new GetUserInfoException("用户id不存在");
            }
        user.setPassword("******");
        return Result.sccuess(user);
    }
    //添加用户
    @PostMapping("")
    public Result addUserList(@RequestBody User user)
    {
        user.setCreateTime(new Date());
        user.setPassword(PasswordUtil.hashPassword(user.getPassword()));
        //查询用户名是否存在
        String username = user.getUsername();
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        List<User> list= userInfoService.list(queryWrapper.eq("username", username));

        if(list.size()>0)
        {
            throw new UsernameIsExistException("用户名已存在");
        }
        boolean save = userInfoService.save(user);
        if(save){
            return Result.sccuess("新增成功");
        }
        return Result.error("新增失败");
    }

    //根据id修改用户
    @PutMapping("")
    public Result updateUser(@RequestBody User user) {
        // 1. 查询原用户信息
        User existingUser = userInfoService.getById(user.getId());

        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        // 2. 只有当用户名被修改时才检查唯一性
        if (!existingUser.getUsername().equals(user.getUsername())) {
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", user.getUsername());
            List<User> list = userInfoService.list(queryWrapper);

            if (!list.isEmpty()) {
                throw new UsernameIsExistException("用户名已存在");
            }
        }

        // 3. 设置更新时间
        user.setUpdateTime(new Date());

        // 4. 构建更新条件
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, user.getId())
                .set(User::getUsername, user.getUsername())
                .set(User::getRole, user.getRole())
                .set(User::getSex, user.getSex())
                .set(User::getStatus, user.getStatus())
                .set(User::getUpdateTime, user.getUpdateTime());

        // 5. 执行更新
        boolean updated = userInfoService.update(null, updateWrapper);
        return updated ? Result.sccuess("修改成功") : Result.error("修改失败");
    }
    //修改个人信息
    @PutMapping("/update")
    public Result userInfoUpdate(
            @RequestParam("id") Integer id,
            @RequestParam("username") String username,
            @RequestParam("phone") String phone,
            @RequestParam("sex") Character sex,
            @RequestParam("email") String email,
            @RequestParam(value = "file", required = false) MultipartFile file) {

        log.info("修改个人信息: id={}, username={}, phone={}, sex={}, email={}, file={}",
                id, username, phone, sex, email, file != null ? file.getOriginalFilename() : "null");

        try {
            Map<String, String> uploadResult=new HashMap<>();
            // 如果有文件上传，处理文件上传
            if (file != null && !file.isEmpty()) {
                uploadResult = minioUtil.uploadFile(file);
                log.info("文件上传成功: {}", uploadResult);
                // 这里可以将文件信息保存到用户信息中
            }

            // 更新用户基本信息
            User user = new User();
            user.setId(id);
            user.setUsername(username);
            user.setPhone(phone);
            user.setSex(sex);
            user.setEmail(email);
            user.setUpdateTime(new Date());
            if(uploadResult.get("url")!=null)
            {
                user.setAvatar(uploadResult.get("url"));
            }

            log.info("修改的用户信息:{}", user);
            boolean updated = userInfoService.updateById(user);
            if (updated) {
                return Result.sccuess("修改成功");
            } else {
                return Result.error("修改失败");
            }

        } catch (MinioConnectException e) {
            // MinIO连接异常会被全局异常处理器处理，这里可以记录日志
            log.warn("文件上传失败，但用户基本信息已更新");
            // 即使文件上传失败，也尝试更新用户基本信息
            User user = new User();
            user.setId(id);
            user.setUsername(username);
            user.setPhone(phone);
            user.setSex(sex);
            user.setEmail(email);
            user.setUpdateTime(new Date());

            boolean updated = userInfoService.updateById(user);
            log.info("ccc:{}", updated);
            if (updated) {
                return Result.error("个人信息修改成功，但头像更新失败（文件服务不可用）");
            } else {
                return Result.error("修改失败");
            }
        }
    }
    
    //根据id删除用户
    @DeleteMapping("/{id}")
    public Result deleteUser(@PathVariable Integer id)
    {

        User byId = userInfoService.getById(id);
        if(byId==null)
        {
            return Result.error("删除异常");
        }
        byId.setDelFlag('1');
        byId.setUpdateTime(new Date());
        boolean b = userInfoService.updateById(byId);
        if(b)
        {
            return Result.sccuess("删除成功");
        }
        return Result.error("删除失败");
    }

    //根据id恢复用户
    @PutMapping("/{id}")
    public Result putUserE(@PathVariable Integer id){
        User byId = userInfoService.getById(id);
        if(byId==null)
        {
            return Result.error("恢复异常");
        }
        byId.setDelFlag('0');
        byId.setUpdateTime(new Date());
        boolean b = userInfoService.updateById(byId);
        if(b){
            return Result.sccuess("恢复成功");
        }

        return Result.error("恢复失败");
    }

    //根据id修改密码
    @PutMapping("/update/passwordEdit")
    public Result updatePasswordEdit(@RequestBody UserPasswordEditDto userPasswordEditDto) {

        //获取id
        User user = userInfoService.getById(userPasswordEditDto.getId());
        //判断旧密码是否正确
        boolean matches = PasswordUtil.verifyPassword(userPasswordEditDto.getOldPassword(),user.getPassword());
        log.info("验证密码:{}", matches);
        if(!matches)
        {
            return Result.error("旧密码不正确");
        }
        if(!userPasswordEditDto.getConfirmPassword().equals(userPasswordEditDto.getNewPassword()))
        {
            return Result.error("两次密码不一致");
        }
        user.setPassword(PasswordUtil.hashPassword(userPasswordEditDto.getNewPassword()));
        boolean b = userInfoService.updateById(user);
        if(b)
        {
            return Result.sccuess("修改成功");
        }
        return Result.error("修改失败");
    }

}
