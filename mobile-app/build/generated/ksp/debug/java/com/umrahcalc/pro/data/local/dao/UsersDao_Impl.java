package com.umrahcalc.pro.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.umrahcalc.pro.data.model.UsersTable;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UsersDao_Impl implements UsersDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UsersTable> __insertionAdapterOfUsersTable;

  private final EntityDeletionOrUpdateAdapter<UsersTable> __deletionAdapterOfUsersTable;

  private final EntityDeletionOrUpdateAdapter<UsersTable> __updateAdapterOfUsersTable;

  private final SharedSQLiteStatement __preparedStmtOfClearAllUsers;

  private final SharedSQLiteStatement __preparedStmtOfUpdateProfile;

  private final SharedSQLiteStatement __preparedStmtOfUpdateLastSyncAt;

  public UsersDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUsersTable = new EntityInsertionAdapter<UsersTable>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `users` (`id`,`agency_id`,`email`,`name`,`phone`,`avatar_url`,`role`,`created_at`,`last_login_at`,`subscription_tier`,`is_subscription_active`,`subscription_expires_at`,`monthly_usage`,`monthly_limit`,`cloud_sync_enabled`,`last_sync_at`,`device_id`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UsersTable entity) {
        statement.bindString(1, entity.getId());
        if (entity.getAgencyId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getAgencyId());
        }
        statement.bindString(3, entity.getEmail());
        if (entity.getName() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getName());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getPhone());
        }
        if (entity.getAvatarUrl() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getAvatarUrl());
        }
        if (entity.getRole() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getRole());
        }
        statement.bindLong(8, entity.getCreatedAt());
        if (entity.getLastLoginAt() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getLastLoginAt());
        }
        statement.bindString(10, entity.getSubscriptionTier());
        final int _tmp = entity.isSubscriptionActive() ? 1 : 0;
        statement.bindLong(11, _tmp);
        if (entity.getSubscriptionExpiresAt() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getSubscriptionExpiresAt());
        }
        statement.bindLong(13, entity.getMonthlyUsage());
        statement.bindLong(14, entity.getMonthlyLimit());
        final int _tmp_1 = entity.getCloudSyncEnabled() ? 1 : 0;
        statement.bindLong(15, _tmp_1);
        if (entity.getLastSyncAt() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getLastSyncAt());
        }
        if (entity.getDeviceId() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getDeviceId());
        }
      }
    };
    this.__deletionAdapterOfUsersTable = new EntityDeletionOrUpdateAdapter<UsersTable>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `users` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UsersTable entity) {
        statement.bindString(1, entity.getId());
      }
    };
    this.__updateAdapterOfUsersTable = new EntityDeletionOrUpdateAdapter<UsersTable>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `users` SET `id` = ?,`agency_id` = ?,`email` = ?,`name` = ?,`phone` = ?,`avatar_url` = ?,`role` = ?,`created_at` = ?,`last_login_at` = ?,`subscription_tier` = ?,`is_subscription_active` = ?,`subscription_expires_at` = ?,`monthly_usage` = ?,`monthly_limit` = ?,`cloud_sync_enabled` = ?,`last_sync_at` = ?,`device_id` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UsersTable entity) {
        statement.bindString(1, entity.getId());
        if (entity.getAgencyId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getAgencyId());
        }
        statement.bindString(3, entity.getEmail());
        if (entity.getName() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getName());
        }
        if (entity.getPhone() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getPhone());
        }
        if (entity.getAvatarUrl() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getAvatarUrl());
        }
        if (entity.getRole() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getRole());
        }
        statement.bindLong(8, entity.getCreatedAt());
        if (entity.getLastLoginAt() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getLastLoginAt());
        }
        statement.bindString(10, entity.getSubscriptionTier());
        final int _tmp = entity.isSubscriptionActive() ? 1 : 0;
        statement.bindLong(11, _tmp);
        if (entity.getSubscriptionExpiresAt() == null) {
          statement.bindNull(12);
        } else {
          statement.bindLong(12, entity.getSubscriptionExpiresAt());
        }
        statement.bindLong(13, entity.getMonthlyUsage());
        statement.bindLong(14, entity.getMonthlyLimit());
        final int _tmp_1 = entity.getCloudSyncEnabled() ? 1 : 0;
        statement.bindLong(15, _tmp_1);
        if (entity.getLastSyncAt() == null) {
          statement.bindNull(16);
        } else {
          statement.bindLong(16, entity.getLastSyncAt());
        }
        if (entity.getDeviceId() == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.getDeviceId());
        }
        statement.bindString(18, entity.getId());
      }
    };
    this.__preparedStmtOfClearAllUsers = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM users";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateProfile = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE users SET name = ?, phone = ?, avatar_url = ?, last_login_at = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateLastSyncAt = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE users SET last_sync_at = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final UsersTable user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUsersTable.insert(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertOrUpdate(final UsersTable user,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUsersTable.insert(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final UsersTable user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfUsersTable.handle(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final UsersTable user, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfUsersTable.handle(user);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAllUsers(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAllUsers.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAllUsers.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateProfile(final String id, final String name, final String phone,
      final String avatarUrl, final long lastLoginAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateProfile.acquire();
        int _argIndex = 1;
        if (name == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, name);
        }
        _argIndex = 2;
        if (phone == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, phone);
        }
        _argIndex = 3;
        if (avatarUrl == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, avatarUrl);
        }
        _argIndex = 4;
        _stmt.bindLong(_argIndex, lastLoginAt);
        _argIndex = 5;
        _stmt.bindString(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateProfile.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateLastSyncAt(final String userId, final long lastSyncAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateLastSyncAt.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, lastSyncAt);
        _argIndex = 2;
        _stmt.bindString(_argIndex, userId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateLastSyncAt.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getUserById(final String userId,
      final Continuation<? super UsersTable> $completion) {
    final String _sql = "SELECT * FROM users WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UsersTable>() {
      @Override
      @Nullable
      public UsersTable call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAgencyId = CursorUtil.getColumnIndexOrThrow(_cursor, "agency_id");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatar_url");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_login_at");
          final int _cursorIndexOfSubscriptionTier = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_tier");
          final int _cursorIndexOfIsSubscriptionActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_subscription_active");
          final int _cursorIndexOfSubscriptionExpiresAt = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_expires_at");
          final int _cursorIndexOfMonthlyUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_usage");
          final int _cursorIndexOfMonthlyLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_limit");
          final int _cursorIndexOfCloudSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "cloud_sync_enabled");
          final int _cursorIndexOfLastSyncAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_sync_at");
          final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "device_id");
          final UsersTable _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAgencyId;
            if (_cursor.isNull(_cursorIndexOfAgencyId)) {
              _tmpAgencyId = null;
            } else {
              _tmpAgencyId = _cursor.getString(_cursorIndexOfAgencyId);
            }
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpRole;
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _tmpRole = null;
            } else {
              _tmpRole = _cursor.getString(_cursorIndexOfRole);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastLoginAt;
            if (_cursor.isNull(_cursorIndexOfLastLoginAt)) {
              _tmpLastLoginAt = null;
            } else {
              _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            }
            final String _tmpSubscriptionTier;
            _tmpSubscriptionTier = _cursor.getString(_cursorIndexOfSubscriptionTier);
            final boolean _tmpIsSubscriptionActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSubscriptionActive);
            _tmpIsSubscriptionActive = _tmp != 0;
            final Long _tmpSubscriptionExpiresAt;
            if (_cursor.isNull(_cursorIndexOfSubscriptionExpiresAt)) {
              _tmpSubscriptionExpiresAt = null;
            } else {
              _tmpSubscriptionExpiresAt = _cursor.getLong(_cursorIndexOfSubscriptionExpiresAt);
            }
            final int _tmpMonthlyUsage;
            _tmpMonthlyUsage = _cursor.getInt(_cursorIndexOfMonthlyUsage);
            final int _tmpMonthlyLimit;
            _tmpMonthlyLimit = _cursor.getInt(_cursorIndexOfMonthlyLimit);
            final boolean _tmpCloudSyncEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCloudSyncEnabled);
            _tmpCloudSyncEnabled = _tmp_1 != 0;
            final Long _tmpLastSyncAt;
            if (_cursor.isNull(_cursorIndexOfLastSyncAt)) {
              _tmpLastSyncAt = null;
            } else {
              _tmpLastSyncAt = _cursor.getLong(_cursorIndexOfLastSyncAt);
            }
            final String _tmpDeviceId;
            if (_cursor.isNull(_cursorIndexOfDeviceId)) {
              _tmpDeviceId = null;
            } else {
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
            }
            _result = new UsersTable(_tmpId,_tmpAgencyId,_tmpEmail,_tmpName,_tmpPhone,_tmpAvatarUrl,_tmpRole,_tmpCreatedAt,_tmpLastLoginAt,_tmpSubscriptionTier,_tmpIsSubscriptionActive,_tmpSubscriptionExpiresAt,_tmpMonthlyUsage,_tmpMonthlyLimit,_tmpCloudSyncEnabled,_tmpLastSyncAt,_tmpDeviceId);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getUserByEmail(final String email,
      final Continuation<? super UsersTable> $completion) {
    final String _sql = "SELECT * FROM users WHERE email = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, email);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UsersTable>() {
      @Override
      @Nullable
      public UsersTable call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAgencyId = CursorUtil.getColumnIndexOrThrow(_cursor, "agency_id");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatar_url");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_login_at");
          final int _cursorIndexOfSubscriptionTier = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_tier");
          final int _cursorIndexOfIsSubscriptionActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_subscription_active");
          final int _cursorIndexOfSubscriptionExpiresAt = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_expires_at");
          final int _cursorIndexOfMonthlyUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_usage");
          final int _cursorIndexOfMonthlyLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_limit");
          final int _cursorIndexOfCloudSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "cloud_sync_enabled");
          final int _cursorIndexOfLastSyncAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_sync_at");
          final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "device_id");
          final UsersTable _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAgencyId;
            if (_cursor.isNull(_cursorIndexOfAgencyId)) {
              _tmpAgencyId = null;
            } else {
              _tmpAgencyId = _cursor.getString(_cursorIndexOfAgencyId);
            }
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpRole;
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _tmpRole = null;
            } else {
              _tmpRole = _cursor.getString(_cursorIndexOfRole);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastLoginAt;
            if (_cursor.isNull(_cursorIndexOfLastLoginAt)) {
              _tmpLastLoginAt = null;
            } else {
              _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            }
            final String _tmpSubscriptionTier;
            _tmpSubscriptionTier = _cursor.getString(_cursorIndexOfSubscriptionTier);
            final boolean _tmpIsSubscriptionActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSubscriptionActive);
            _tmpIsSubscriptionActive = _tmp != 0;
            final Long _tmpSubscriptionExpiresAt;
            if (_cursor.isNull(_cursorIndexOfSubscriptionExpiresAt)) {
              _tmpSubscriptionExpiresAt = null;
            } else {
              _tmpSubscriptionExpiresAt = _cursor.getLong(_cursorIndexOfSubscriptionExpiresAt);
            }
            final int _tmpMonthlyUsage;
            _tmpMonthlyUsage = _cursor.getInt(_cursorIndexOfMonthlyUsage);
            final int _tmpMonthlyLimit;
            _tmpMonthlyLimit = _cursor.getInt(_cursorIndexOfMonthlyLimit);
            final boolean _tmpCloudSyncEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCloudSyncEnabled);
            _tmpCloudSyncEnabled = _tmp_1 != 0;
            final Long _tmpLastSyncAt;
            if (_cursor.isNull(_cursorIndexOfLastSyncAt)) {
              _tmpLastSyncAt = null;
            } else {
              _tmpLastSyncAt = _cursor.getLong(_cursorIndexOfLastSyncAt);
            }
            final String _tmpDeviceId;
            if (_cursor.isNull(_cursorIndexOfDeviceId)) {
              _tmpDeviceId = null;
            } else {
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
            }
            _result = new UsersTable(_tmpId,_tmpAgencyId,_tmpEmail,_tmpName,_tmpPhone,_tmpAvatarUrl,_tmpRole,_tmpCreatedAt,_tmpLastLoginAt,_tmpSubscriptionTier,_tmpIsSubscriptionActive,_tmpSubscriptionExpiresAt,_tmpMonthlyUsage,_tmpMonthlyLimit,_tmpCloudSyncEnabled,_tmpLastSyncAt,_tmpDeviceId);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<UsersTable> getUserByIdFlow(final String userId) {
    final String _sql = "SELECT * FROM users WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<UsersTable>() {
      @Override
      @Nullable
      public UsersTable call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAgencyId = CursorUtil.getColumnIndexOrThrow(_cursor, "agency_id");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatar_url");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_login_at");
          final int _cursorIndexOfSubscriptionTier = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_tier");
          final int _cursorIndexOfIsSubscriptionActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_subscription_active");
          final int _cursorIndexOfSubscriptionExpiresAt = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_expires_at");
          final int _cursorIndexOfMonthlyUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_usage");
          final int _cursorIndexOfMonthlyLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_limit");
          final int _cursorIndexOfCloudSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "cloud_sync_enabled");
          final int _cursorIndexOfLastSyncAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_sync_at");
          final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "device_id");
          final UsersTable _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAgencyId;
            if (_cursor.isNull(_cursorIndexOfAgencyId)) {
              _tmpAgencyId = null;
            } else {
              _tmpAgencyId = _cursor.getString(_cursorIndexOfAgencyId);
            }
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpRole;
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _tmpRole = null;
            } else {
              _tmpRole = _cursor.getString(_cursorIndexOfRole);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastLoginAt;
            if (_cursor.isNull(_cursorIndexOfLastLoginAt)) {
              _tmpLastLoginAt = null;
            } else {
              _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            }
            final String _tmpSubscriptionTier;
            _tmpSubscriptionTier = _cursor.getString(_cursorIndexOfSubscriptionTier);
            final boolean _tmpIsSubscriptionActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSubscriptionActive);
            _tmpIsSubscriptionActive = _tmp != 0;
            final Long _tmpSubscriptionExpiresAt;
            if (_cursor.isNull(_cursorIndexOfSubscriptionExpiresAt)) {
              _tmpSubscriptionExpiresAt = null;
            } else {
              _tmpSubscriptionExpiresAt = _cursor.getLong(_cursorIndexOfSubscriptionExpiresAt);
            }
            final int _tmpMonthlyUsage;
            _tmpMonthlyUsage = _cursor.getInt(_cursorIndexOfMonthlyUsage);
            final int _tmpMonthlyLimit;
            _tmpMonthlyLimit = _cursor.getInt(_cursorIndexOfMonthlyLimit);
            final boolean _tmpCloudSyncEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCloudSyncEnabled);
            _tmpCloudSyncEnabled = _tmp_1 != 0;
            final Long _tmpLastSyncAt;
            if (_cursor.isNull(_cursorIndexOfLastSyncAt)) {
              _tmpLastSyncAt = null;
            } else {
              _tmpLastSyncAt = _cursor.getLong(_cursorIndexOfLastSyncAt);
            }
            final String _tmpDeviceId;
            if (_cursor.isNull(_cursorIndexOfDeviceId)) {
              _tmpDeviceId = null;
            } else {
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
            }
            _result = new UsersTable(_tmpId,_tmpAgencyId,_tmpEmail,_tmpName,_tmpPhone,_tmpAvatarUrl,_tmpRole,_tmpCreatedAt,_tmpLastLoginAt,_tmpSubscriptionTier,_tmpIsSubscriptionActive,_tmpSubscriptionExpiresAt,_tmpMonthlyUsage,_tmpMonthlyLimit,_tmpCloudSyncEnabled,_tmpLastSyncAt,_tmpDeviceId);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<UsersTable> getUserByEmailFlow(final String email) {
    final String _sql = "SELECT * FROM users WHERE email = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, email);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<UsersTable>() {
      @Override
      @Nullable
      public UsersTable call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAgencyId = CursorUtil.getColumnIndexOrThrow(_cursor, "agency_id");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatar_url");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_login_at");
          final int _cursorIndexOfSubscriptionTier = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_tier");
          final int _cursorIndexOfIsSubscriptionActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_subscription_active");
          final int _cursorIndexOfSubscriptionExpiresAt = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_expires_at");
          final int _cursorIndexOfMonthlyUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_usage");
          final int _cursorIndexOfMonthlyLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_limit");
          final int _cursorIndexOfCloudSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "cloud_sync_enabled");
          final int _cursorIndexOfLastSyncAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_sync_at");
          final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "device_id");
          final UsersTable _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAgencyId;
            if (_cursor.isNull(_cursorIndexOfAgencyId)) {
              _tmpAgencyId = null;
            } else {
              _tmpAgencyId = _cursor.getString(_cursorIndexOfAgencyId);
            }
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpRole;
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _tmpRole = null;
            } else {
              _tmpRole = _cursor.getString(_cursorIndexOfRole);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastLoginAt;
            if (_cursor.isNull(_cursorIndexOfLastLoginAt)) {
              _tmpLastLoginAt = null;
            } else {
              _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            }
            final String _tmpSubscriptionTier;
            _tmpSubscriptionTier = _cursor.getString(_cursorIndexOfSubscriptionTier);
            final boolean _tmpIsSubscriptionActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSubscriptionActive);
            _tmpIsSubscriptionActive = _tmp != 0;
            final Long _tmpSubscriptionExpiresAt;
            if (_cursor.isNull(_cursorIndexOfSubscriptionExpiresAt)) {
              _tmpSubscriptionExpiresAt = null;
            } else {
              _tmpSubscriptionExpiresAt = _cursor.getLong(_cursorIndexOfSubscriptionExpiresAt);
            }
            final int _tmpMonthlyUsage;
            _tmpMonthlyUsage = _cursor.getInt(_cursorIndexOfMonthlyUsage);
            final int _tmpMonthlyLimit;
            _tmpMonthlyLimit = _cursor.getInt(_cursorIndexOfMonthlyLimit);
            final boolean _tmpCloudSyncEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCloudSyncEnabled);
            _tmpCloudSyncEnabled = _tmp_1 != 0;
            final Long _tmpLastSyncAt;
            if (_cursor.isNull(_cursorIndexOfLastSyncAt)) {
              _tmpLastSyncAt = null;
            } else {
              _tmpLastSyncAt = _cursor.getLong(_cursorIndexOfLastSyncAt);
            }
            final String _tmpDeviceId;
            if (_cursor.isNull(_cursorIndexOfDeviceId)) {
              _tmpDeviceId = null;
            } else {
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
            }
            _result = new UsersTable(_tmpId,_tmpAgencyId,_tmpEmail,_tmpName,_tmpPhone,_tmpAvatarUrl,_tmpRole,_tmpCreatedAt,_tmpLastLoginAt,_tmpSubscriptionTier,_tmpIsSubscriptionActive,_tmpSubscriptionExpiresAt,_tmpMonthlyUsage,_tmpMonthlyLimit,_tmpCloudSyncEnabled,_tmpLastSyncAt,_tmpDeviceId);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<UsersTable>> getAllUsers() {
    final String _sql = "SELECT * FROM users ORDER BY created_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"users"}, new Callable<List<UsersTable>>() {
      @Override
      @NonNull
      public List<UsersTable> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAgencyId = CursorUtil.getColumnIndexOrThrow(_cursor, "agency_id");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatar_url");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_login_at");
          final int _cursorIndexOfSubscriptionTier = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_tier");
          final int _cursorIndexOfIsSubscriptionActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_subscription_active");
          final int _cursorIndexOfSubscriptionExpiresAt = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_expires_at");
          final int _cursorIndexOfMonthlyUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_usage");
          final int _cursorIndexOfMonthlyLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_limit");
          final int _cursorIndexOfCloudSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "cloud_sync_enabled");
          final int _cursorIndexOfLastSyncAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_sync_at");
          final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "device_id");
          final List<UsersTable> _result = new ArrayList<UsersTable>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UsersTable _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAgencyId;
            if (_cursor.isNull(_cursorIndexOfAgencyId)) {
              _tmpAgencyId = null;
            } else {
              _tmpAgencyId = _cursor.getString(_cursorIndexOfAgencyId);
            }
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpRole;
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _tmpRole = null;
            } else {
              _tmpRole = _cursor.getString(_cursorIndexOfRole);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastLoginAt;
            if (_cursor.isNull(_cursorIndexOfLastLoginAt)) {
              _tmpLastLoginAt = null;
            } else {
              _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            }
            final String _tmpSubscriptionTier;
            _tmpSubscriptionTier = _cursor.getString(_cursorIndexOfSubscriptionTier);
            final boolean _tmpIsSubscriptionActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSubscriptionActive);
            _tmpIsSubscriptionActive = _tmp != 0;
            final Long _tmpSubscriptionExpiresAt;
            if (_cursor.isNull(_cursorIndexOfSubscriptionExpiresAt)) {
              _tmpSubscriptionExpiresAt = null;
            } else {
              _tmpSubscriptionExpiresAt = _cursor.getLong(_cursorIndexOfSubscriptionExpiresAt);
            }
            final int _tmpMonthlyUsage;
            _tmpMonthlyUsage = _cursor.getInt(_cursorIndexOfMonthlyUsage);
            final int _tmpMonthlyLimit;
            _tmpMonthlyLimit = _cursor.getInt(_cursorIndexOfMonthlyLimit);
            final boolean _tmpCloudSyncEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCloudSyncEnabled);
            _tmpCloudSyncEnabled = _tmp_1 != 0;
            final Long _tmpLastSyncAt;
            if (_cursor.isNull(_cursorIndexOfLastSyncAt)) {
              _tmpLastSyncAt = null;
            } else {
              _tmpLastSyncAt = _cursor.getLong(_cursorIndexOfLastSyncAt);
            }
            final String _tmpDeviceId;
            if (_cursor.isNull(_cursorIndexOfDeviceId)) {
              _tmpDeviceId = null;
            } else {
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
            }
            _item = new UsersTable(_tmpId,_tmpAgencyId,_tmpEmail,_tmpName,_tmpPhone,_tmpAvatarUrl,_tmpRole,_tmpCreatedAt,_tmpLastLoginAt,_tmpSubscriptionTier,_tmpIsSubscriptionActive,_tmpSubscriptionExpiresAt,_tmpMonthlyUsage,_tmpMonthlyLimit,_tmpCloudSyncEnabled,_tmpLastSyncAt,_tmpDeviceId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllUsersList(final Continuation<? super List<UsersTable>> $completion) {
    final String _sql = "SELECT * FROM users ORDER BY created_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<UsersTable>>() {
      @Override
      @NonNull
      public List<UsersTable> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAgencyId = CursorUtil.getColumnIndexOrThrow(_cursor, "agency_id");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfAvatarUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "avatar_url");
          final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfLastLoginAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_login_at");
          final int _cursorIndexOfSubscriptionTier = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_tier");
          final int _cursorIndexOfIsSubscriptionActive = CursorUtil.getColumnIndexOrThrow(_cursor, "is_subscription_active");
          final int _cursorIndexOfSubscriptionExpiresAt = CursorUtil.getColumnIndexOrThrow(_cursor, "subscription_expires_at");
          final int _cursorIndexOfMonthlyUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_usage");
          final int _cursorIndexOfMonthlyLimit = CursorUtil.getColumnIndexOrThrow(_cursor, "monthly_limit");
          final int _cursorIndexOfCloudSyncEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "cloud_sync_enabled");
          final int _cursorIndexOfLastSyncAt = CursorUtil.getColumnIndexOrThrow(_cursor, "last_sync_at");
          final int _cursorIndexOfDeviceId = CursorUtil.getColumnIndexOrThrow(_cursor, "device_id");
          final List<UsersTable> _result = new ArrayList<UsersTable>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UsersTable _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpAgencyId;
            if (_cursor.isNull(_cursorIndexOfAgencyId)) {
              _tmpAgencyId = null;
            } else {
              _tmpAgencyId = _cursor.getString(_cursorIndexOfAgencyId);
            }
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            final String _tmpPhone;
            if (_cursor.isNull(_cursorIndexOfPhone)) {
              _tmpPhone = null;
            } else {
              _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            }
            final String _tmpAvatarUrl;
            if (_cursor.isNull(_cursorIndexOfAvatarUrl)) {
              _tmpAvatarUrl = null;
            } else {
              _tmpAvatarUrl = _cursor.getString(_cursorIndexOfAvatarUrl);
            }
            final String _tmpRole;
            if (_cursor.isNull(_cursorIndexOfRole)) {
              _tmpRole = null;
            } else {
              _tmpRole = _cursor.getString(_cursorIndexOfRole);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final Long _tmpLastLoginAt;
            if (_cursor.isNull(_cursorIndexOfLastLoginAt)) {
              _tmpLastLoginAt = null;
            } else {
              _tmpLastLoginAt = _cursor.getLong(_cursorIndexOfLastLoginAt);
            }
            final String _tmpSubscriptionTier;
            _tmpSubscriptionTier = _cursor.getString(_cursorIndexOfSubscriptionTier);
            final boolean _tmpIsSubscriptionActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSubscriptionActive);
            _tmpIsSubscriptionActive = _tmp != 0;
            final Long _tmpSubscriptionExpiresAt;
            if (_cursor.isNull(_cursorIndexOfSubscriptionExpiresAt)) {
              _tmpSubscriptionExpiresAt = null;
            } else {
              _tmpSubscriptionExpiresAt = _cursor.getLong(_cursorIndexOfSubscriptionExpiresAt);
            }
            final int _tmpMonthlyUsage;
            _tmpMonthlyUsage = _cursor.getInt(_cursorIndexOfMonthlyUsage);
            final int _tmpMonthlyLimit;
            _tmpMonthlyLimit = _cursor.getInt(_cursorIndexOfMonthlyLimit);
            final boolean _tmpCloudSyncEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCloudSyncEnabled);
            _tmpCloudSyncEnabled = _tmp_1 != 0;
            final Long _tmpLastSyncAt;
            if (_cursor.isNull(_cursorIndexOfLastSyncAt)) {
              _tmpLastSyncAt = null;
            } else {
              _tmpLastSyncAt = _cursor.getLong(_cursorIndexOfLastSyncAt);
            }
            final String _tmpDeviceId;
            if (_cursor.isNull(_cursorIndexOfDeviceId)) {
              _tmpDeviceId = null;
            } else {
              _tmpDeviceId = _cursor.getString(_cursorIndexOfDeviceId);
            }
            _item = new UsersTable(_tmpId,_tmpAgencyId,_tmpEmail,_tmpName,_tmpPhone,_tmpAvatarUrl,_tmpRole,_tmpCreatedAt,_tmpLastLoginAt,_tmpSubscriptionTier,_tmpIsSubscriptionActive,_tmpSubscriptionExpiresAt,_tmpMonthlyUsage,_tmpMonthlyLimit,_tmpCloudSyncEnabled,_tmpLastSyncAt,_tmpDeviceId);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLastSyncAt(final String userId, final Continuation<? super Long> $completion) {
    final String _sql = "SELECT last_sync_at FROM users WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, userId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            if (_cursor.isNull(0)) {
              _result = null;
            } else {
              _result = _cursor.getLong(0);
            }
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
