package org.jeecg.tickets.museum.view;

import lombok.Data;
import org.jeecg.tickets.museum.entity.MuseumReserve;

import java.util.List;
@Data
public class MuseumReserveView {
    String museumId;
    List<MuseumReserve> reserves;
}
