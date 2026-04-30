package com.anynomit.apexprepai.enums;

import com.fasterxml.jackson.annotation.JsonFormat;


public enum Option {
    A('A'),
    B('B'),
    C('C'),
    D('D');

    private final char value;

    Option(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }
}
