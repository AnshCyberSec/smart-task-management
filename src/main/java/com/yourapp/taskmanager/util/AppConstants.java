package com.yourapp.taskmanager.util;

public class AppConstants {

    // API Paths
    public static final String BASE_API = "/api/v1";
    public static final String AUTH_API = BASE_API + "/auth";
    public static final String USER_API = BASE_API + "/users";
    public static final String TASK_API = BASE_API + "/tasks";

    // JWT Constants
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";
    public static final String TOKEN_TYPE = "JWT";

    // Role Constants
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_MANAGER = "MANAGER";
    public static final String ROLE_USER = "USER";

    // Cache Names
    public static final String USER_CACHE = "users";
    public static final String TASK_CACHE = "tasks";

    // Default Values
    public static final int DEFAULT_PAGE_NUMBER = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIR = "desc";

    // Validation Constants
    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 50;

    // Email Subjects
    public static final String EMAIL_VERIFICATION_SUBJECT = "Verify Your Email";
    public static final String PASSWORD_RESET_SUBJECT = "Password Reset Request";
    public static final String TASK_REMINDER_SUBJECT = "Task Reminder";

    // Token Expiry (in minutes)
    public static final int JWT_EXPIRY_MINUTES = 60;
    public static final int PASSWORD_RESET_TOKEN_EXPIRY_MINUTES = 30;
    public static final int EMAIL_VERIFICATION_TOKEN_EXPIRY_HOURS = 24;
}