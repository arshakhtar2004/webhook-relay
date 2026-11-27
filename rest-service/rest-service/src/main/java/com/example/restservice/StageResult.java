package com.example.restservice;

public record StageResult(String stage, String content, int id, StageResult next) { }
