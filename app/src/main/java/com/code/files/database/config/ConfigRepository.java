package com.code.files.database.config;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.code.files.network.model.config.Configuration;

public class ConfigRepository {
    private ConfigDao configDao;
    private final LiveData<Configuration> configLiveData;

    public ConfigRepository(Application application) {
        ConfigDatabase database = ConfigDatabase.getInstance(application);
        configDao = database.configDao();
        configLiveData = configDao.observeConfigData(1);
    }

    public void insert(Configuration configuration) {
        ConfigDatabase.databaseWriteExecutor.execute(() -> {
            configDao.insertConfigData(configuration);
        });
    }

    public void update(Configuration configuration) {
        ConfigDatabase.databaseWriteExecutor.execute(()-> {
            configDao.updateConfigData(configuration);
        });
    }

    public void deleteAll(){
        ConfigDatabase.databaseWriteExecutor.execute(()->{
            configDao.deleteAllConfigData();
        });
    }

    public LiveData<Configuration> getConfigLiveData() {
        return configLiveData;
    }
}
