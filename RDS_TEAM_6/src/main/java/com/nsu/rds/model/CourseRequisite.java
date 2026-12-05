/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.nsu.rds.model;

import java.time.OffsetDateTime;

public class CourseRequisite {

    private Long requisiteId;
    private String courseCode;
    private String requisiteCode;
    private String requisiteType;
    private String minGrade;
    private OffsetDateTime createdAt;

    // Default constructor
    public CourseRequisite() {
    }

    // Parameterized constructor
    public CourseRequisite(String courseCode, String requisiteCode,
                           String requisiteType, String minGrade) {
        this.courseCode = courseCode;
        this.requisiteCode = requisiteCode;
        this.requisiteType = requisiteType;
        this.minGrade = minGrade;
    }

    // Getters and Setters
    public Long getRequisiteId() {
        return requisiteId;
    }

    public void setRequisiteId(Long requisiteId) {
        this.requisiteId = requisiteId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getRequisiteCode() {
        return requisiteCode;
    }

    public void setRequisiteCode(String requisiteCode) {
        this.requisiteCode = requisiteCode;
    }

    public String getRequisiteType() {
        return requisiteType;
    }

    public void setRequisiteType(String requisiteType) {
        this.requisiteType = requisiteType;
    }

    public String getMinGrade() {
        return minGrade;
    }

    public void setMinGrade(String minGrade) {
        this.minGrade = minGrade;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}