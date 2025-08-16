package com.springvroom.dtos;

import lombok.Data;

import java.util.List;

@Data
public class VroomResponseDTO {
    private Integer code;
    private String error;
    private Summary summary;
    private List<VroomRequestDTO.Job> unassigned;
    private List<Route> routes;

    @Data
    public static class Route {
        private Integer vehicle;
        private List<Step> steps;
        private Long cost;  // Changed to Long
        private Long setup;
        private Long service;
        private Long duration;
        private Long waiting_time;
        private Integer priority;
        private List<Violation> violations;
        private List<Integer> delivery;
        private List<Integer> pickup;
        private String description;
        private String geometry;
        private Long distance;  // Changed to Long
        private List<Long> amount;
    }

    @Data
    public static class Summary {
        private Long cost;  // Changed to Long
        private Integer routes;
        private Integer unassigned;
        private Long setup;
        private Long service;
        private Long duration;
        private Long waiting_time;
        private Integer priority;
        private List<Violation> violations;
        private List<Integer> delivery;
        private List<Integer> pickup;
        private Long distance;  // Changed to Long
        private List<Long> amount;
        private ComputingTimes computing_times;
    }

    @Data
    public static class ComputingTimes{
        private Long loading;
        private Long solving;
        private Long routing;
    }

    @Data
    public static class Step {
        private String type;
        private Long arrival;
        private Long duration;
        private Long setup;
        private Long service;
        private Long waiting_time;
        private List<Violation> violations;
        private String description;
        private List<Double> location;
        private Integer location_index;  // Corrected to match request (single Integer)
        private Integer id;
        private Integer job;
        private List<Integer> load;
        private Long distance;  // Changed to Long
    }

    @Data
    public static class Violation {
        private String cause;
        private Long duration;  // Changed to Long
    }
}