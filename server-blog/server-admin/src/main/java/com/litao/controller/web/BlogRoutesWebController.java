package com.litao.controller.web;

import com.litao.Result;
import com.litao.controller.RouterController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class BlogRoutesWebController extends BaseWebController  {
    @Autowired
    private RouterController routerController;
    @GetMapping("/routes")
    public Result getRoutes() {


        return routerController.getAllRouters(null, null);
    }
}
