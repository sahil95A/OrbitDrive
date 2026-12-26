package org.example.uberprojectlocationservice.services;

import org.example.uberprojectlocationservice.dto.DriverLocationDto;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.sql.Driver;
import java.util.ArrayList;
import java.util.List;
@Service

public class RedisLocationServiceImpl implements LocationService {
    private static final String DRIVER_GEO_OPS_KEY = "drivers";

    private static final Double SEARCH_RADIUS = 5.0;

    private final StringRedisTemplate stringRedisTemplate;

    // Update constructor injection:


    public RedisLocationServiceImpl(StringRedisTemplate stringredisTemplate) {
        this.stringRedisTemplate = stringredisTemplate;
    }

    @Override
    public Boolean saveDriverLocation(String driverId, Double latitude, Double longitude) {
        GeoOperations<String, String> geoOps = stringRedisTemplate.opsForGeo();
        geoOps.add(
                DRIVER_GEO_OPS_KEY,
                new RedisGeoCommands.GeoLocation<>(
                        driverId,
                        new Point(
                                longitude,
                                latitude)));
        return true;
    }

    @Override
    public List<DriverLocationDto> getNearByDriver(Double latitude, Double longitude) {

        GeoOperations<String, String> geoOps = stringRedisTemplate.opsForGeo();

        Distance radius = new Distance(SEARCH_RADIUS, Metrics.KILOMETERS);

        // Redis stores a point as (longitude, latitude), so X = longitude and Y = latitude
        Circle within = new Circle(new Point(longitude, latitude), radius);

        GeoResults<RedisGeoCommands.GeoLocation<String>> results = geoOps.radius(DRIVER_GEO_OPS_KEY, within);
        List<DriverLocationDto> drivers = new ArrayList<>();
        for (GeoResult<RedisGeoCommands.GeoLocation<String>> result : results) {
            Point point= geoOps.position(DRIVER_GEO_OPS_KEY,result.getContent().getName()).get(0);

            DriverLocationDto driverLocation = DriverLocationDto.builder()
                    .driverId(result.getContent().getName())
                    .latitude(point.getY())
                    .longitude(point.getX())
                    .build();
            drivers.add(driverLocation);
        }
        return drivers;
    }
}