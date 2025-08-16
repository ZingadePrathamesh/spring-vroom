package com.springvroom.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class VroomRequestDTO {
    private List<Job> jobs;
    private List<Shipment> shipments;
    @NotNull(message = "vehicles cannot be null")
    private List<Vehicle> vehicles;
    @NotNull(message = "matrix cannot be null for custom matrix mode")
    @Size(min = 1, message = "durationMatrix must not be empty")
    private List<List<Long>> matrix;
    @NotNull(message = "distanceMatrix cannot be null for custom matrix mode")
    @JsonProperty("distances")
    private List<List<Long>> distanceMatrix;
    private Options options;

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class Job {
        private Integer id;
        private String description;
        private List<Double> location;
        private Integer location_index;  // Corrected from List<Integer>
        private Long setup;
        private Long service;
        private Long setup_per_type;
        private Long service_per_type;
        private List<Integer> delivery;
        private List<Integer> pickup;
        private List<Integer> skills;
        @Min(value = 0, message = "priority must be between [0, 100]")
        @Max(value = 100, message = "priority must be between [0,100]")
        private Integer priority;
        private List<List<Long>> time_windows;  // Changed to Long for consistency
        private String type;
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class Shipment {
        private ShipmentStep pickup;
        private ShipmentStep delivery;
        private List<Integer> amount;
        private List<Integer> skills;
        @Min(value = 0, message = "priority must be between [0, 100]")
        @Max(value = 100, message = "priority must be between [0,100]")
        private Integer priority;
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class ShipmentStep {
        private Integer id;
        private String description;
        private List<Double> location;
        private Integer location_index;  // Corrected from List<Integer>
        private Long setup;
        private Long service;
        private Long setup_per_type;
        private Long service_per_type;
        private List<List<Long>> time_windows;  // Changed to Long
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class Vehicle {
        private Integer id;
        @Pattern(regexp = "car|bike|foot", message = "profile must be car, bike, foot.")
        private String profile;
        private String description;
        private List<Double> start;
        private Integer start_index;  // Corrected from List<Integer>
        private List<Double> end;
        private Integer end_index;  // Corrected from List<Integer>
        private List<Integer> capacity;
        private Cost costs;
        private List<Integer> skills;
        private String type;
        private List<List<Long>> time_windows;  // Changed to Long
        private List<Break> breaks;
        @Min(value = 0, message = "speed_factor must be a double value between 0 and 5, up to two decimals.")
        @Max(value = 5, message = "speed_factor must be a double value between 0 and 5, up to two decimals.")
        private Double speed_factor;
        private Integer max_tasks;
        private Integer max_travel_time;
        private Integer max_distance;
        private List<VehicleStep> steps;
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class Break {
        private Integer id;
        private List<List<Long>> time_windows;  // Changed to Long
        private Long service;
        private String description;
        private List<Integer> max_load;
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class VehicleStep {
        @Pattern(regexp = "start|job|pickup|delivery|break|end", message = "type must be start|job|pickup|delivery|break|end.")
        private String type;
        private Integer id;
        private Integer service_after;
        private Integer service_at;
        private Integer service_before;
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class Cost {
        private Integer fixed;
        private Integer per_hour;
        private Integer per_km;
    }

    @Data
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class Options {
        private Boolean g;  // Geometry output flag
        private Integer threads; // Number of threads (-t)
        private String logLevel; // Log level (-l, e.g., "info", "debug")
    }
}
