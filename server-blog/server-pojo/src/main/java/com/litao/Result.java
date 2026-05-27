package com.litao;

import com.litao.constant.HttpStatus;

import java.util.HashMap;

public class Result extends HashMap<String,Object> {
    private static final String CODE_TAG="code";
    private static final String MSG_TAG="msg";
    private static final String DATA_TAG="data";

    public Result() {

    }
    public Result(int code, String msg, Object data) {
        super.put(CODE_TAG,code);
        super.put(MSG_TAG,msg);
        if(data!=null)
        {
            super.put(DATA_TAG,data);
        }
    }


    public static Result sccuess(){
        return new Result(HttpStatus.SUCCESS,"操作成功",null);
    }

    public static Result sccuess(String msg){
        return new Result(HttpStatus.SUCCESS,msg,null);
    }
    public static Result sccuess(Object data)
    {
        return new Result(HttpStatus.SUCCESS,"操作成功",data);
    }
    public static Result sccuess(String msg, Object data)
    {
        return new Result(HttpStatus.SUCCESS,msg,data);
    }



    public static Result error(){
        return new Result(HttpStatus.ERROR,"操作失败",null);
    }

    public static Result error(String msg){
        return new Result(HttpStatus.ERROR,msg,null);
    }

    public static Result error(String msg, Object data){
        return new Result(HttpStatus.ERROR,msg,null);
    }
    public static Result error(int code ,String msg)
    {
        return new Result(code,msg,null);
    }
/**
 * 方便链式调用
 * */
    @Override
    public Result put(String key, Object value) {
        super.put(key, value);
        return this;
    }
    public static Result put2(String key, Object value)
    {
        return new Result().put(key,value);
    }

}
