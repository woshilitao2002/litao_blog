package com.litao.service;

public interface VisitCountService {
    boolean recordVisit(String ip);
    long getVisitCount();
    void syncToDatabase();
}
