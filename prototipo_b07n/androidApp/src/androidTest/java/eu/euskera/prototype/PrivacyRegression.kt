package eu.euskera.prototype

import android.app.Activity
import android.app.Instrumentation
import android.os.Bundle
import java.io.File
import java.time.Instant

/** Real packaged SQLite/files on an isolated Android test profile. No microphone, user data or text logs. */
object PrivacyRegression {
    fun run(instrumentation: Instrumentation) {
        val root=File(instrumentation.targetContext.cacheDir,"b27-regression-${uuid()}").canonicalFile
        val report=StringBuilder(); var failures=0
        fun scenario(name: String, action: () -> Unit) {
            try { action(); report.appendLine("PASS $name") }
            catch(_: Throwable) { failures++; report.appendLine("FAIL $name (details withheld)") }
        }
        fun absent(home: File, value: String) {
            check(home.walkTopDown().filter { it.isFile }.none { it.readBytes().toString(Charsets.UTF_8).contains(value) }) { "PRIVATE_BYTES_RETAINED" }
        }
        try {
            scenario("erase-reopen-backup-ledger") {
                val home=File(root,"complete"); val secret="private-"+uuid(); val old=File(root,"external-before.zip")
                Store(home).use { s ->
                    s.save(secret)
                    val now=Instant.now().toString()
                    SqliteProgressRepository(s).append(LearningEvent(uuid(),uuid(),s.deviceId(),1,now,now,"attempt_recorded",obj("response_original" to str(secret))))
                    s.backupDatabase(File(home,"pre_migration_${uuid()}.sqlite"))
                    val bytes=Wav.tone(1); val hash=sha(bytes)
                    File(s.media,"$hash.wav").writeBytes(bytes); s.exec("INSERT INTO media VALUES(?,?)",hash,bytes.size.toString())
                    ProductBackup.export(s,old); PrivacyData.erase(s)
                }
                Store(home).use { s ->
                    check(s.attempts().isEmpty() && SqliteProgressRepository(s).state().attempts.isEmpty())
                    check(ProductBackup.incompatibility(s,Backup.preview(old)) != null)
                    check(runCatching { Backup.restore(s,Backup.preview(old)) }.isFailure)
                    check(s.scalar("SELECT count(*) FROM media")=="0"); s.checkIntegrity()
                    val after=File(root,"after.zip"); ProductBackup.export(s,after)
                    Store(File(root,"restore")).use { copy ->
                        repeat(2) { Backup.restore(copy,Backup.preview(after)) }
                        check(runCatching { Backup.restore(copy,Backup.preview(old)) }.isFailure)
                    }
                }
                absent(home,secret); absent(File(root,"restore"),secret); check(old.isFile)
            }
            scenario("rollback-preserves-data-and-internal-copy") {
                Store(File(root,"rollback")).use { s ->
                    val secret="private-"+uuid(); s.save(secret)
                    val before=s.snapshot(); val copy=File(s.directory,"pre_migration_${uuid()}.sqlite"); s.backupDatabase(copy)
                    check(runCatching { PrivacyData.erase(s) { if(it==1) error("INJECTED") } }.isFailure)
                    check(s.snapshot()==before && copy.isFile); s.checkIntegrity()
                }
            }
            scenario("committed-interruption-recovered-on-open") {
                val home=File(root,"interrupted"); val secret="private-"+uuid()
                Store(home).use { s ->
                    s.save(secret); s.backupDatabase(File(home,"pre_migration_${uuid()}.sqlite"))
                    check(runCatching { PrivacyData.erase(s) { if(it==2) error("INJECTED") } }.isFailure)
                    check(File(home,".b27-cleanup.json").isFile)
                }
                Store(home).use { check(it.attempts().isEmpty()); it.checkIntegrity() }
                check(!File(home,".b27-cleanup.json").exists()); absent(home,secret)
            }
        } finally {
            check(root.parentFile==instrumentation.targetContext.cacheDir.canonicalFile && root.name.startsWith("b27-regression-"))
            root.deleteRecursively()
        }
        report.appendLine("B27 failures=$failures; synthetic profiles only; no TalkBack or Moto evidence")
        instrumentation.finish(if(failures==0) Activity.RESULT_OK else Activity.RESULT_CANCELED,
            Bundle().apply { putString("stream","\n$report") })
    }
}
