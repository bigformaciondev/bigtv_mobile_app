package com.code.files.database.continueWatching;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ContinueWatchingRepo {

    private ArrayList<ContinueWatchingModel> contentArrayList = new ArrayList<>();

    private ContinueWatchingDao continueWatchingDao;
    private LiveData<List<ContinueWatchingModel>> allContents;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ContinueWatchingRepo(Application application) {
        ContinueWatchingDatabase continueWatchingDB = ContinueWatchingDatabase.getInstance(application);
        continueWatchingDao = continueWatchingDB.continueWatchingDao();
        allContents = continueWatchingDao.getAllContent();
    }

    public void insert(ContinueWatchingModel continueWatchingModel){
        executor.execute(() -> {
            continueWatchingDao.insertInfo(continueWatchingModel);
            Log.e("123", "Inserted");
        });
    }

    public void update(ContinueWatchingModel continueWatchingModel){
        executor.execute(() -> {
            continueWatchingDao.updateInfo(continueWatchingModel);
            Log.e("123", "updated: " + continueWatchingModel.getPosition());
        });
    }

    public void delete(ContinueWatchingModel continueWatchingModel){
        executor.execute(() -> continueWatchingDao.delete(continueWatchingModel));
    }

    public void deleteAllContent(){
        executor.execute(() -> continueWatchingDao.deleteAll());
    }

    public LiveData<List<ContinueWatchingModel>> getAllContents(){
        return allContents;
    }

}
