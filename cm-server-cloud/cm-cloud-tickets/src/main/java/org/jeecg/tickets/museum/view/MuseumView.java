package org.jeecg.tickets.museum.view;

import lombok.Data;

@Data
public class MuseumView {
    String museumId;
    String museumName;
    String museumAddress;
    String coverUri;
    String coordinate;
    String museumContact;
    String museumSummary;
    String openingTime;
    String openingDays;
    String closingTime;
    String limitTime;
}
