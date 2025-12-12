package org.jeecg.tickets.museum.entity;

import lombok.Data;

@Data
public class Museum {
    String museumId;
    String museumName;
    String museumAddress;
    String coordinate;
    String museumContact;
    String museumSummary;
    String openingTime;
    String closingTime;

}
