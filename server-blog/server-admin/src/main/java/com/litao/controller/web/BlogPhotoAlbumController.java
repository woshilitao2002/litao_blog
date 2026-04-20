package com.litao.controller.web;

import com.litao.Result;
import com.litao.controller.BlogPhotoController;
import com.litao.controller.PhotoAlbumController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BlogPhotoAlbumController extends BaseWebController {
    @Autowired
    private PhotoAlbumController photoAlbumController;
    @Autowired
    private BlogPhotoController blogPhotoController;
    @GetMapping("/albums/list")
    public Result getAlbumList() {
        return photoAlbumController.getAlbumList(null,1,10);
    }
    @GetMapping("/albums/{id}")
    public Result getAlbumDetail(@PathVariable Integer id) {
        return blogPhotoController.getPhotoList(id,1,20);
    }

}
