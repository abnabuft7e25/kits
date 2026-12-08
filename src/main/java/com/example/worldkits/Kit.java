package com.example.worldkits;

import java.util.Arrays;

public class Kit {
    public String name = "Kit";
    public String head = "";
    public String chest = "";
    public String legs = "";
    public String feet = "";
    public String offhand = "";
    public String[] hotbar = new String[9];

    public Kit() {
        Arrays.fill(hotbar, "");
    }

    public Kit(String name) {
        this();
        this.name = name;
    }
}
