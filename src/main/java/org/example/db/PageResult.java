package org.example.db;

import lombok.Value;

import java.util.List;

@Value
public class PageResult<T> {
    List<T> records;
    long totalRecords;
    int page;
    int size;
}

