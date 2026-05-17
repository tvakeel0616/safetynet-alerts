package com.safetynet.alerts.views;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChildAlert {

    List<Child> children;
    List<Adult> houseHoldMembers;

}
