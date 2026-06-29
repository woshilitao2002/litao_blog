package com.litao.context;

public class BaseContext {
   public static ThreadLocal<Integer> threadLocal = new ThreadLocal<>();
   public static void setUserId(Integer id){
       threadLocal.set(id);
   }
   public static Integer getUserId()
   {
       return threadLocal.get();
   }
   public static void removeUserId(){
       threadLocal.remove();
   }

}
