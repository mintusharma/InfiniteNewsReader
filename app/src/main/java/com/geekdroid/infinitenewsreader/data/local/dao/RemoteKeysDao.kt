package com.geekdroid.infinitenewsreader.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.geekdroid.infinitenewsreader.data.local.entity.RemoteKeysEntity

@Dao
interface RemoteKeysDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRemoteKeys(remoteKeys: List<RemoteKeysEntity>)

    @Query("SELECT * FROM remote_keys WHERE articleUrl = :articleUrl")
    suspend fun getRemoteKeysByArticleUrl(articleUrl: String): RemoteKeysEntity?

    @Query("DELETE FROM remote_keys")
    suspend fun clearAllRemoteKeys()

    //Fetch the most recently cached page number
    @Query("SELECT MAX(currentPage) FROM remote_keys")
    suspend fun getLastRemotePage(): Int?
}