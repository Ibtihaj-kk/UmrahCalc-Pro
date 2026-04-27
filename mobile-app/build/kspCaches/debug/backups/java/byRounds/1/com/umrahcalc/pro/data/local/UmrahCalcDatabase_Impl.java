package com.umrahcalc.pro.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.umrahcalc.pro.data.local.dao.AuditLogsDao;
import com.umrahcalc.pro.data.local.dao.AuditLogsDao_Impl;
import com.umrahcalc.pro.data.local.dao.CalendarEventsDao;
import com.umrahcalc.pro.data.local.dao.CalendarEventsDao_Impl;
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotsDao;
import com.umrahcalc.pro.data.local.dao.QuoteSnapshotsDao_Impl;
import com.umrahcalc.pro.data.local.dao.QuotesDao;
import com.umrahcalc.pro.data.local.dao.QuotesDao_Impl;
import com.umrahcalc.pro.data.local.dao.TemplatesDao;
import com.umrahcalc.pro.data.local.dao.TemplatesDao_Impl;
import com.umrahcalc.pro.data.local.dao.UsersDao;
import com.umrahcalc.pro.data.local.dao.UsersDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class UmrahCalcDatabase_Impl extends UmrahCalcDatabase {
  private volatile QuotesDao _quotesDao;

  private volatile QuoteSnapshotsDao _quoteSnapshotsDao;

  private volatile TemplatesDao _templatesDao;

  private volatile CalendarEventsDao _calendarEventsDao;

  private volatile AuditLogsDao _auditLogsDao;

  private volatile UsersDao _usersDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(4) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `quotes` (`id` TEXT NOT NULL, `versionNumber` INTEGER NOT NULL, `parentQuoteId` TEXT, `status` TEXT NOT NULL, `expiryDate` INTEGER, `agentMarginType` TEXT NOT NULL, `agentMarginValue` TEXT NOT NULL, `pax` INTEGER NOT NULL, `sarRate` TEXT NOT NULL, `hotelsMakkah` TEXT NOT NULL, `hotelsMadinah` TEXT NOT NULL, `transports` TEXT NOT NULL, `ticketPkr` TEXT NOT NULL, `visaSar` TEXT NOT NULL, `ziyaratSar` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `acceptedAt` INTEGER, `customer_name` TEXT NOT NULL, `customer_phone` TEXT, `customer_email` TEXT, `customer_notes` TEXT, `dates_departureDate` INTEGER NOT NULL, `dates_arrivalDate` INTEGER NOT NULL, `calculated_totalSar` TEXT NOT NULL, `calculated_totalPkr` TEXT NOT NULL, `calculated_perPersonPkr` TEXT NOT NULL, `calculated_agentFinalPricePkr` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`parentQuoteId`) REFERENCES `quotes`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotes_createdAt` ON `quotes` (`createdAt`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotes_status` ON `quotes` (`status`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotes_status_acceptedAt` ON `quotes` (`status`, `acceptedAt`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quotes_parentQuoteId` ON `quotes` (`parentQuoteId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `quote_snapshots` (`id` TEXT NOT NULL, `quoteId` TEXT NOT NULL, `versionNumber` INTEGER NOT NULL, `snapshotData` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `createdBy` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`quoteId`) REFERENCES `quotes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_quote_snapshots_quoteId` ON `quote_snapshots` (`quoteId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_quote_snapshots_quoteId_versionNumber` ON `quote_snapshots` (`quoteId`, `versionNumber`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `templates` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `templateData` TEXT NOT NULL, `variableFields` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_templates_name` ON `templates` (`name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `calendar_events` (`id` TEXT NOT NULL, `quoteId` TEXT NOT NULL, `customerName` TEXT NOT NULL, `departureDate` INTEGER NOT NULL, `arrivalDate` INTEGER NOT NULL, `durationMakkah` INTEGER NOT NULL, `durationMadinah` INTEGER NOT NULL, `hotelNames` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`quoteId`) REFERENCES `quotes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_calendar_events_quoteId` ON `calendar_events` (`quoteId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_events_departureDate` ON `calendar_events` (`departureDate`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `audit_logs` (`id` TEXT NOT NULL, `quoteId` TEXT NOT NULL, `action` TEXT NOT NULL, `agentName` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `details` TEXT, PRIMARY KEY(`id`), FOREIGN KEY(`quoteId`) REFERENCES `quotes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_quoteId` ON `audit_logs` (`quoteId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_audit_logs_timestamp` ON `audit_logs` (`timestamp`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `users` (`id` TEXT NOT NULL, `agency_id` TEXT, `email` TEXT NOT NULL, `name` TEXT, `phone` TEXT, `avatar_url` TEXT, `role` TEXT, `created_at` INTEGER NOT NULL, `last_login_at` INTEGER, `subscription_tier` TEXT NOT NULL, `is_subscription_active` INTEGER NOT NULL, `subscription_expires_at` INTEGER, `monthly_usage` INTEGER NOT NULL, `monthly_limit` INTEGER NOT NULL, `cloud_sync_enabled` INTEGER NOT NULL, `last_sync_at` INTEGER, `device_id` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'b8662e1002c59e023e5ae8becd11e909')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `quotes`");
        db.execSQL("DROP TABLE IF EXISTS `quote_snapshots`");
        db.execSQL("DROP TABLE IF EXISTS `templates`");
        db.execSQL("DROP TABLE IF EXISTS `calendar_events`");
        db.execSQL("DROP TABLE IF EXISTS `audit_logs`");
        db.execSQL("DROP TABLE IF EXISTS `users`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsQuotes = new HashMap<String, TableInfo.Column>(28);
        _columnsQuotes.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("versionNumber", new TableInfo.Column("versionNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("parentQuoteId", new TableInfo.Column("parentQuoteId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("expiryDate", new TableInfo.Column("expiryDate", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("agentMarginType", new TableInfo.Column("agentMarginType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("agentMarginValue", new TableInfo.Column("agentMarginValue", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("pax", new TableInfo.Column("pax", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("sarRate", new TableInfo.Column("sarRate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("hotelsMakkah", new TableInfo.Column("hotelsMakkah", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("hotelsMadinah", new TableInfo.Column("hotelsMadinah", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("transports", new TableInfo.Column("transports", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("ticketPkr", new TableInfo.Column("ticketPkr", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("visaSar", new TableInfo.Column("visaSar", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("ziyaratSar", new TableInfo.Column("ziyaratSar", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("acceptedAt", new TableInfo.Column("acceptedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("customer_name", new TableInfo.Column("customer_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("customer_phone", new TableInfo.Column("customer_phone", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("customer_email", new TableInfo.Column("customer_email", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("customer_notes", new TableInfo.Column("customer_notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("dates_departureDate", new TableInfo.Column("dates_departureDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("dates_arrivalDate", new TableInfo.Column("dates_arrivalDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("calculated_totalSar", new TableInfo.Column("calculated_totalSar", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("calculated_totalPkr", new TableInfo.Column("calculated_totalPkr", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("calculated_perPersonPkr", new TableInfo.Column("calculated_perPersonPkr", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuotes.put("calculated_agentFinalPricePkr", new TableInfo.Column("calculated_agentFinalPricePkr", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysQuotes = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysQuotes.add(new TableInfo.ForeignKey("quotes", "SET NULL", "NO ACTION", Arrays.asList("parentQuoteId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesQuotes = new HashSet<TableInfo.Index>(4);
        _indicesQuotes.add(new TableInfo.Index("index_quotes_createdAt", false, Arrays.asList("createdAt"), Arrays.asList("ASC")));
        _indicesQuotes.add(new TableInfo.Index("index_quotes_status", false, Arrays.asList("status"), Arrays.asList("ASC")));
        _indicesQuotes.add(new TableInfo.Index("index_quotes_status_acceptedAt", false, Arrays.asList("status", "acceptedAt"), Arrays.asList("ASC", "ASC")));
        _indicesQuotes.add(new TableInfo.Index("index_quotes_parentQuoteId", false, Arrays.asList("parentQuoteId"), Arrays.asList("ASC")));
        final TableInfo _infoQuotes = new TableInfo("quotes", _columnsQuotes, _foreignKeysQuotes, _indicesQuotes);
        final TableInfo _existingQuotes = TableInfo.read(db, "quotes");
        if (!_infoQuotes.equals(_existingQuotes)) {
          return new RoomOpenHelper.ValidationResult(false, "quotes(com.umrahcalc.pro.data.model.Quote).\n"
                  + " Expected:\n" + _infoQuotes + "\n"
                  + " Found:\n" + _existingQuotes);
        }
        final HashMap<String, TableInfo.Column> _columnsQuoteSnapshots = new HashMap<String, TableInfo.Column>(6);
        _columnsQuoteSnapshots.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuoteSnapshots.put("quoteId", new TableInfo.Column("quoteId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuoteSnapshots.put("versionNumber", new TableInfo.Column("versionNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuoteSnapshots.put("snapshotData", new TableInfo.Column("snapshotData", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuoteSnapshots.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuoteSnapshots.put("createdBy", new TableInfo.Column("createdBy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysQuoteSnapshots = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysQuoteSnapshots.add(new TableInfo.ForeignKey("quotes", "CASCADE", "NO ACTION", Arrays.asList("quoteId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesQuoteSnapshots = new HashSet<TableInfo.Index>(2);
        _indicesQuoteSnapshots.add(new TableInfo.Index("index_quote_snapshots_quoteId", false, Arrays.asList("quoteId"), Arrays.asList("ASC")));
        _indicesQuoteSnapshots.add(new TableInfo.Index("index_quote_snapshots_quoteId_versionNumber", true, Arrays.asList("quoteId", "versionNumber"), Arrays.asList("ASC", "ASC")));
        final TableInfo _infoQuoteSnapshots = new TableInfo("quote_snapshots", _columnsQuoteSnapshots, _foreignKeysQuoteSnapshots, _indicesQuoteSnapshots);
        final TableInfo _existingQuoteSnapshots = TableInfo.read(db, "quote_snapshots");
        if (!_infoQuoteSnapshots.equals(_existingQuoteSnapshots)) {
          return new RoomOpenHelper.ValidationResult(false, "quote_snapshots(com.umrahcalc.pro.data.model.QuoteSnapshot).\n"
                  + " Expected:\n" + _infoQuoteSnapshots + "\n"
                  + " Found:\n" + _existingQuoteSnapshots);
        }
        final HashMap<String, TableInfo.Column> _columnsTemplates = new HashMap<String, TableInfo.Column>(6);
        _columnsTemplates.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTemplates.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTemplates.put("templateData", new TableInfo.Column("templateData", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTemplates.put("variableFields", new TableInfo.Column("variableFields", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTemplates.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTemplates.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTemplates = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTemplates = new HashSet<TableInfo.Index>(1);
        _indicesTemplates.add(new TableInfo.Index("index_templates_name", true, Arrays.asList("name"), Arrays.asList("ASC")));
        final TableInfo _infoTemplates = new TableInfo("templates", _columnsTemplates, _foreignKeysTemplates, _indicesTemplates);
        final TableInfo _existingTemplates = TableInfo.read(db, "templates");
        if (!_infoTemplates.equals(_existingTemplates)) {
          return new RoomOpenHelper.ValidationResult(false, "templates(com.umrahcalc.pro.data.model.Template).\n"
                  + " Expected:\n" + _infoTemplates + "\n"
                  + " Found:\n" + _existingTemplates);
        }
        final HashMap<String, TableInfo.Column> _columnsCalendarEvents = new HashMap<String, TableInfo.Column>(8);
        _columnsCalendarEvents.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("quoteId", new TableInfo.Column("quoteId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("customerName", new TableInfo.Column("customerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("departureDate", new TableInfo.Column("departureDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("arrivalDate", new TableInfo.Column("arrivalDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("durationMakkah", new TableInfo.Column("durationMakkah", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("durationMadinah", new TableInfo.Column("durationMadinah", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCalendarEvents.put("hotelNames", new TableInfo.Column("hotelNames", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCalendarEvents = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysCalendarEvents.add(new TableInfo.ForeignKey("quotes", "CASCADE", "NO ACTION", Arrays.asList("quoteId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesCalendarEvents = new HashSet<TableInfo.Index>(2);
        _indicesCalendarEvents.add(new TableInfo.Index("index_calendar_events_quoteId", true, Arrays.asList("quoteId"), Arrays.asList("ASC")));
        _indicesCalendarEvents.add(new TableInfo.Index("index_calendar_events_departureDate", false, Arrays.asList("departureDate"), Arrays.asList("ASC")));
        final TableInfo _infoCalendarEvents = new TableInfo("calendar_events", _columnsCalendarEvents, _foreignKeysCalendarEvents, _indicesCalendarEvents);
        final TableInfo _existingCalendarEvents = TableInfo.read(db, "calendar_events");
        if (!_infoCalendarEvents.equals(_existingCalendarEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "calendar_events(com.umrahcalc.pro.data.model.CalendarEvent).\n"
                  + " Expected:\n" + _infoCalendarEvents + "\n"
                  + " Found:\n" + _existingCalendarEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsAuditLogs = new HashMap<String, TableInfo.Column>(6);
        _columnsAuditLogs.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("quoteId", new TableInfo.Column("quoteId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("action", new TableInfo.Column("action", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("agentName", new TableInfo.Column("agentName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAuditLogs.put("details", new TableInfo.Column("details", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAuditLogs = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysAuditLogs.add(new TableInfo.ForeignKey("quotes", "CASCADE", "NO ACTION", Arrays.asList("quoteId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesAuditLogs = new HashSet<TableInfo.Index>(2);
        _indicesAuditLogs.add(new TableInfo.Index("index_audit_logs_quoteId", false, Arrays.asList("quoteId"), Arrays.asList("ASC")));
        _indicesAuditLogs.add(new TableInfo.Index("index_audit_logs_timestamp", false, Arrays.asList("timestamp"), Arrays.asList("ASC")));
        final TableInfo _infoAuditLogs = new TableInfo("audit_logs", _columnsAuditLogs, _foreignKeysAuditLogs, _indicesAuditLogs);
        final TableInfo _existingAuditLogs = TableInfo.read(db, "audit_logs");
        if (!_infoAuditLogs.equals(_existingAuditLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "audit_logs(com.umrahcalc.pro.data.model.AuditLog).\n"
                  + " Expected:\n" + _infoAuditLogs + "\n"
                  + " Found:\n" + _existingAuditLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsUsers = new HashMap<String, TableInfo.Column>(17);
        _columnsUsers.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("agency_id", new TableInfo.Column("agency_id", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("email", new TableInfo.Column("email", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("phone", new TableInfo.Column("phone", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("avatar_url", new TableInfo.Column("avatar_url", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("role", new TableInfo.Column("role", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("last_login_at", new TableInfo.Column("last_login_at", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("subscription_tier", new TableInfo.Column("subscription_tier", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("is_subscription_active", new TableInfo.Column("is_subscription_active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("subscription_expires_at", new TableInfo.Column("subscription_expires_at", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("monthly_usage", new TableInfo.Column("monthly_usage", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("monthly_limit", new TableInfo.Column("monthly_limit", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("cloud_sync_enabled", new TableInfo.Column("cloud_sync_enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("last_sync_at", new TableInfo.Column("last_sync_at", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("device_id", new TableInfo.Column("device_id", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUsers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUsers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUsers = new TableInfo("users", _columnsUsers, _foreignKeysUsers, _indicesUsers);
        final TableInfo _existingUsers = TableInfo.read(db, "users");
        if (!_infoUsers.equals(_existingUsers)) {
          return new RoomOpenHelper.ValidationResult(false, "users(com.umrahcalc.pro.data.model.UsersTable).\n"
                  + " Expected:\n" + _infoUsers + "\n"
                  + " Found:\n" + _existingUsers);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "b8662e1002c59e023e5ae8becd11e909", "46b0d8d4c08120e526c4b5281ab99065");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "quotes","quote_snapshots","templates","calendar_events","audit_logs","users");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `quotes`");
      _db.execSQL("DELETE FROM `quote_snapshots`");
      _db.execSQL("DELETE FROM `templates`");
      _db.execSQL("DELETE FROM `calendar_events`");
      _db.execSQL("DELETE FROM `audit_logs`");
      _db.execSQL("DELETE FROM `users`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(QuotesDao.class, QuotesDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(QuoteSnapshotsDao.class, QuoteSnapshotsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TemplatesDao.class, TemplatesDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CalendarEventsDao.class, CalendarEventsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AuditLogsDao.class, AuditLogsDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UsersDao.class, UsersDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public QuotesDao quotesDao() {
    if (_quotesDao != null) {
      return _quotesDao;
    } else {
      synchronized(this) {
        if(_quotesDao == null) {
          _quotesDao = new QuotesDao_Impl(this);
        }
        return _quotesDao;
      }
    }
  }

  @Override
  public QuoteSnapshotsDao quoteSnapshotsDao() {
    if (_quoteSnapshotsDao != null) {
      return _quoteSnapshotsDao;
    } else {
      synchronized(this) {
        if(_quoteSnapshotsDao == null) {
          _quoteSnapshotsDao = new QuoteSnapshotsDao_Impl(this);
        }
        return _quoteSnapshotsDao;
      }
    }
  }

  @Override
  public TemplatesDao templatesDao() {
    if (_templatesDao != null) {
      return _templatesDao;
    } else {
      synchronized(this) {
        if(_templatesDao == null) {
          _templatesDao = new TemplatesDao_Impl(this);
        }
        return _templatesDao;
      }
    }
  }

  @Override
  public CalendarEventsDao calendarEventsDao() {
    if (_calendarEventsDao != null) {
      return _calendarEventsDao;
    } else {
      synchronized(this) {
        if(_calendarEventsDao == null) {
          _calendarEventsDao = new CalendarEventsDao_Impl(this);
        }
        return _calendarEventsDao;
      }
    }
  }

  @Override
  public AuditLogsDao auditLogsDao() {
    if (_auditLogsDao != null) {
      return _auditLogsDao;
    } else {
      synchronized(this) {
        if(_auditLogsDao == null) {
          _auditLogsDao = new AuditLogsDao_Impl(this);
        }
        return _auditLogsDao;
      }
    }
  }

  @Override
  public UsersDao usersDao() {
    if (_usersDao != null) {
      return _usersDao;
    } else {
      synchronized(this) {
        if(_usersDao == null) {
          _usersDao = new UsersDao_Impl(this);
        }
        return _usersDao;
      }
    }
  }
}
