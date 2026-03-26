package com.code.files.database.config;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.code.files.network.model.config.Configuration;

public class ConfigViewModel extends AndroidViewModel {
    private ConfigRepository repository;
    private final LiveData<Configuration> configLiveData;
    private final Observer<Configuration> cacheObserver;
    private volatile Configuration configuration;

    public ConfigViewModel( Application application){
        super(application);
        repository = new ConfigRepository(application);
        configLiveData = repository.getConfigLiveData();
        cacheObserver = value -> configuration = value;
        configLiveData.observeForever(cacheObserver);
    }

    public void insert(Configuration configuration){
        repository.insert(configuration);
    }

    public void update(Configuration configuration){
        repository.update(configuration);
    }

    public void deleteAll(){
        repository.deleteAll();
    }

    public LiveData<Configuration> getConfigLiveData() {
        return configLiveData;
    }

    public Configuration getConfigData(){
         return configuration;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        try {
            configLiveData.removeObserver(cacheObserver);
        } catch (Exception ignored) {}
    }
}
