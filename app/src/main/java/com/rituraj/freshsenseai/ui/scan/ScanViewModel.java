package com.rituraj.freshsenseai.ui.scan;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.rituraj.freshsenseai.model.ScanResult;

import java.util.ArrayList;
import java.util.List;

public class ScanViewModel extends ViewModel {

    private MutableLiveData<List<ScanResult>> scanResults = new MutableLiveData<>();
    private List<ScanResult> resultsList = new ArrayList<>();

    public ScanViewModel() {
        scanResults.setValue(resultsList);
    }

    public LiveData<List<ScanResult>> getScanResults() {
        return scanResults;
    }

    public void saveScanResult(ScanResult result) {
        resultsList.add(0, result); // Add to beginning
        scanResults.setValue(resultsList);
    }

    public void clearResults() {
        resultsList.clear();
        scanResults.setValue(resultsList);
    }
}