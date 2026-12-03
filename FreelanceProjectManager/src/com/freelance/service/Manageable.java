package com.freelance.service;

import com.freelance.exception.DuplicateRecordException;
import com.freelance.exception.RecordNotFoundException;
import java.util.List;

public interface Manageable<T> {
    void addRecord(T item) throws DuplicateRecordException;
    List<T> getAllRecords();
    void updateRecord(T item) throws RecordNotFoundException;
    void deleteRecord(String id) throws RecordNotFoundException;
    List<T> searchRecords(String keyword);
}
