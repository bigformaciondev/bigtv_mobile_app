package com.code.files.database.homeContent;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.code.files.models.home_content.HomeContent;

public class HomeContentRepository {
    private HomeContentDao homeContentDao;
    private LiveData<HomeContent> homeContentLiveData;
    private volatile HomeContent homeContent = null;

    public HomeContentRepository(Application application){
        HomeContentDatabase database = HomeContentDatabase.getInstance(application);
        homeContentDao = database.homeContentDao();
        homeContentLiveData = homeContentDao.getLiveHomeContentData();
    }

    public void insert(HomeContent homeContent){
        HomeContentDatabase.databaseWriteExecutor.execute(() -> {
            homeContentDao.insertHomeContentData(homeContent);
        });
    }

    public void update(HomeContent homeContent){
        HomeContentDatabase.databaseWriteExecutor.execute(() -> {
            homeContentDao.updateHomeContentData(homeContent);
            Log.e("HomeContentDatabase", "Data updated to database");
        });
    }

    public LiveData<HomeContent> getLiveHomeContentData(){
        return homeContentLiveData;
    }

    public HomeContent getHomeContentData(){
        if (homeContent == null) {
            try {
                java.util.concurrent.Future<HomeContent> future =
                    HomeContentDatabase.databaseWriteExecutor.submit(() -> homeContentDao.getHomeContentData());
                homeContent = future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return homeContent;
    }

    public void invalidateCache() {
        homeContent = null;
    }

    public void delete(){
        HomeContentDatabase.databaseWriteExecutor.execute(() -> {
            homeContentDao.deleteAllHomeContentData();
            Log.e("HomeContentDatabase", "All HomeContent data has been deleted.");
        });
    }

}
