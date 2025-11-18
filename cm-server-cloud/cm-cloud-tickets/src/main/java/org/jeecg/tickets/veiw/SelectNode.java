package org.jeecg.tickets.veiw;

import lombok.Data;

@Data
public class SelectNode {
    public SelectNode(String label, String value) {
        this.label = label;
        this.value = value;
    }

    String label;
    String value;
}
