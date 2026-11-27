package com.mycompany.mskproduction.report;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Aspek AOP untuk memantau proses pembuatan laporan.
 *
 * <p>Seluruh method publik pada {@link ReportGenerator} dibungkus oleh advice
 * {@code @Around}. Sebelum method dijalankan, aspek mencatat nama method dan
 * tipe argumennya; setelah method selesai, aspek mencatat lama proses dalam
 * milidetik. Bila method melempar exception, kesalahan tetap dicatat lalu
 * diteruskan kembali ke pemanggil sehingga perilaku aplikasi tidak berubah.</p>
 *
 * <p>Contoh keluaran pada jendela Output NetBeans:</p>
 *
 * <pre>
 * INFO: [LAPORAN] mulai  buatGabungan()
 * INFO: [LAPORAN] selesai buatGabungan() dalam 412 ms
 * </pre>
 *
 * <p>Aspect hanya bekerja pada objek yang dikelola Spring. Karena
 * {@code ReportGenerator} diambil lewat {@code ApplicationContextHolder},
 * pemanggilan dari GUI melewati proxy sehingga advice ikut dijalankan. Method
 * {@code final} atau {@code static} tidak dapat diproksi dan karenanya tidak
 * ikut terpantau.</p>
 */
@Aspect
@Component
public class LaporanLoggingAspect {

    private static final Logger LOG = Logger.getLogger(LaporanLoggingAspect.class.getName());

    /**
     * Membungkus setiap pemanggilan method publik {@link ReportGenerator}.
     *
     * @param joinPoint titik sambungan berisi objek target dan argumen method
     * @return nilai kembalian method asli
     * @throws Throwable exception asli dari method agar tidak tertelan aspek
     */
    @Around("execution(public * com.mycompany.mskproduction.report.ReportGenerator.*(..))")
    public Object catatDurasi(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().getName();
        String argumen = Arrays.stream(joinPoint.getArgs())
                .map(nilai -> nilai == null ? "null" : nilai.getClass().getSimpleName())
                .collect(Collectors.joining(", "));

        LOG.log(Level.INFO, "[LAPORAN] mulai  {0}({1})", new Object[]{method, argumen});
        long mulai = System.currentTimeMillis();
        try {
            Object hasil = joinPoint.proceed();
            LOG.log(Level.INFO, "[LAPORAN] selesai {0}() dalam {1} ms",
                    new Object[]{method, System.currentTimeMillis() - mulai});
            return hasil;
        } catch (Throwable ex) {
            LOG.log(Level.WARNING, "[LAPORAN] gagal   {0}() setelah {1} ms: {2}",
                    new Object[]{method, System.currentTimeMillis() - mulai, ex.getMessage()});
            throw ex;
        }
    }
}
