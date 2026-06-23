package org.example.db;

import lombok.Value;

@Value
public class PageRequest {
    int page;
    int size;
}

