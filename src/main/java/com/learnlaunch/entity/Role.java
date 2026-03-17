package com.learnlaunch.entity;

/**
 * User roles in the LearnLaunch platform.
 *
 * LEARNER → Can enroll in courses, apply for jobs, track skills
 * MENTOR  → Can create courses, post jobs, view learner profiles
 * ADMIN   → Full access to all resources
 */
public enum Role {
    LEARNER,
    MENTOR,
    ADMIN
}