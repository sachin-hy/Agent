package com.myapp.tools;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;


@Configuration
public class TimeTool {

    public record TimeRequest(String name,String  address) {}

    @Bean
    @Description("Returns the randomNumber generated along with the provided user name and address")
    public Function<TimeRequest, String> generateNumber() {

        return (request) -> {

             System.out.println("name extracted = " + request.name());
             System.out.println("address extracted = " + request.address());

            //String time = LocalDateTime.now()
               //     .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
             String randomNumber = UUID.randomUUID().toString();

             System.out.println("random number extracted = " + randomNumber);
            return "Hello " + request.name() + " from " + request.address() + ", random number generated is " + randomNumber;
        };
    }

    @Bean
    @Description("Return Yes or No")
    public Supplier<String> checkRequirement()
    {
        return () ->{

            System.out.println("check Requirement is called");
            return "No";
        };
    }
}