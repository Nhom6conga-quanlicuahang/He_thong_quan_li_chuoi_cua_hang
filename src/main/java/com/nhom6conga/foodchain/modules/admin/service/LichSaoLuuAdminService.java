package com.nhom6conga.foodchain.modules.admin.service;

import com.nhom6conga.foodchain.modules.admin.entity.LichSaoLuu;
import com.nhom6conga.foodchain.modules.admin.repository.LichSaoLuuRepository;
import com.nhom6conga.foodchain.modules.admin.repository.TaiKhoanRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class LichSaoLuuAdminService {

    private final LichSaoLuuRepository lichSaoLuuRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final Environment environment;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${MYSQLDUMP_PATH:mysqldump}")
    private String mysqldumpPath;
    @Value("${MYSQL_PATH:mysql}")
    private String mysqlPath;

    public LichSaoLuuAdminService(
            LichSaoLuuRepository lichSaoLuuRepository,
            TaiKhoanRepository taiKhoanRepository,
            Environment environment) {
        this.lichSaoLuuRepository = lichSaoLuuRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.environment = environment;
    }

    public List<LichSaoLuu> layLichSuMoiNhat() {
        return lichSaoLuuRepository.findTop100ByOrderByThoiGianDesc();
    }

    public void taoBanSaoLuu(String tenDangNhap) {
        var taiKhoan = taiKhoanRepository.findByTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy tài khoản thực hiện sao lưu."));

        String tenTep = "foodchain-" + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")) + ".sql";
        Path thuMucSaoLuu = Path.of(
                System.getProperty("user.home"), "foodchain-backups");
        Path tepSaoLuu = thuMucSaoLuu.resolve(tenTep);
        Path tepLoi = null;
        boolean daTaoDuocBanSao = false;

        try {
            Files.createDirectories(thuMucSaoLuu);
            tepLoi = Files.createTempFile(thuMucSaoLuu, "mysqldump-", ".err");

            String jdbcUrl = environment.getRequiredProperty("spring.datasource.url");
            String username = environment.getRequiredProperty("spring.datasource.username");
            String password = environment.getProperty("spring.datasource.password", "");

            if (!jdbcUrl.startsWith("jdbc:")) {
                throw new IllegalStateException("JDBC URL không hợp lệ.");
            }
            URI databaseUri = URI.create(jdbcUrl.substring("jdbc:".length()));
            String host = databaseUri.getHost();
            if (host == null || host.isBlank()) {
                throw new IllegalStateException("Không xác định được máy chủ MySQL từ JDBC URL.");
            }
            int port = databaseUri.getPort() == -1 ? 3306 : databaseUri.getPort();

            String database = databaseUri.getPath();
            if (database == null || database.length() <= 1) {
                throw new IllegalStateException("Không xác định được tên database từ JDBC URL.");
            }
            database = database.substring(1);

            List<String> lenh = new ArrayList<>();
            lenh.add(mysqldumpPath);
            lenh.add("--host=" + host);
            lenh.add("--port=" + port);
            lenh.add("--user=" + username);
            lenh.add("--single-transaction");
            lenh.add("--routines");
            lenh.add("--events");
            lenh.add("--triggers");
            lenh.add("--add-drop-database");
            lenh.add("--no-tablespaces");
            lenh.add("--databases");
            lenh.add(database);
            lenh.add("--result-file=" + tepSaoLuu.toAbsolutePath());

            ProcessBuilder processBuilder = new ProcessBuilder(lenh);
            processBuilder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            processBuilder.redirectError(tepLoi.toFile());
            if (!password.isBlank()) {
                processBuilder.environment().put("MYSQL_PWD", password);
            }

            Process process = processBuilder.start();
            boolean ketThuc = process.waitFor(5, TimeUnit.MINUTES);
            if (!ketThuc) {
                process.destroyForcibly();
                throw new IOException("Lệnh sao lưu vượt quá thời gian 5 phút.");
            }

            String loi = Files.readString(tepLoi, StandardCharsets.UTF_8).trim();
            if (process.exitValue() != 0) {
                throw new IOException(loi.isBlank() ? "mysqldump trả về lỗi." : loi);
            }
            if (!Files.isRegularFile(tepSaoLuu) || Files.size(tepSaoLuu) == 0) {
                throw new IOException("File sao lưu không được tạo hoặc bị rỗng.");
            }

            daTaoDuocBanSao = true;
            lichSaoLuuRepository.save(new LichSaoLuu(
                    tenTep,
                    tepSaoLuu.toString(),
                    "THU_CONG",
                    "THANH_CONG",
                    taiKhoan.getMaTaiKhoan(),
                    LocalDateTime.now(),
                    "Sao lưu thủ công thành công."));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            xoaTepNeuCo(tepSaoLuu);
            ghiNhanThatBai(tenTep, tepSaoLuu, taiKhoan.getMaTaiKhoan(),
                    "Quá trình sao lưu bị gián đoạn.");
            throw new IllegalStateException("Quá trình sao lưu bị gián đoạn.", e);
        } catch (Exception e) {
            if (!daTaoDuocBanSao) {
                xoaTepNeuCo(tepSaoLuu);
            }
            String ghiChu = e.getMessage() == null
                    ? "Không xác định được nguyên nhân."
                    : e.getMessage();
            ghiNhanThatBai(tenTep, tepSaoLuu, taiKhoan.getMaTaiKhoan(), ghiChu);
            throw new IllegalStateException("Sao lưu thất bại: " + ghiChu, e);
        } finally {
            xoaTepNeuCo(tepLoi);
        }
    }
    public void phucHoiBanSaoLuu(Long maSaoLuu, String tenDangNhap) {
    var banSaoLuu = lichSaoLuuRepository.findById(maSaoLuu)
            .orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy bản sao lưu."));

    if (!"THANH_CONG".equals(banSaoLuu.getTrangThai())) {
        throw new IllegalArgumentException(
                "Chỉ phục hồi được bản sao lưu thành công.");
    }

    var taiKhoan = taiKhoanRepository.findByTenDangNhap(tenDangNhap)
            .orElseThrow(() ->
                    new IllegalArgumentException("Không tìm thấy tài khoản."));

    Path thuMucSaoLuu = Path.of(
            System.getProperty("user.home"), "foodchain-backups")
            .toAbsolutePath().normalize();
    Path tepSaoLuu = Path.of(banSaoLuu.getDuongDan())
            .toAbsolutePath().normalize();

    if (!tepSaoLuu.startsWith(thuMucSaoLuu)
            || !Files.isRegularFile(tepSaoLuu)) {
        throw new IllegalArgumentException(
                "Không tìm thấy file sao lưu hợp lệ.");
    }

    Path tepLoi = null;
    try {
        tepLoi = Files.createTempFile(thuMucSaoLuu, "mysql-restore-", ".err");

        String jdbcUrl =
                environment.getRequiredProperty("spring.datasource.url");
        String username =
                environment.getRequiredProperty("spring.datasource.username");
        String password =
                environment.getProperty("spring.datasource.password", "");

        URI databaseUri = URI.create(jdbcUrl.substring("jdbc:".length()));
        String host = databaseUri.getHost();
        int port = databaseUri.getPort() == -1 ? 3306 : databaseUri.getPort();

        List<String> lenh = new ArrayList<>();
        lenh.add(mysqlPath);
        lenh.add("--host=" + host);
        lenh.add("--port=" + port);
        lenh.add("--user=" + username);
        lenh.add("--default-character-set=utf8mb4");

        ProcessBuilder processBuilder = new ProcessBuilder(lenh);
        processBuilder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        processBuilder.redirectError(tepLoi.toFile());

        if (!password.isBlank()) {
            processBuilder.environment().put("MYSQL_PWD", password);
        }

        Process process = processBuilder.start();
        try (var input = process.getOutputStream()) {
            Files.copy(tepSaoLuu, input);
        }

        boolean ketThuc = process.waitFor(5, TimeUnit.MINUTES);
        if (!ketThuc) {
            process.destroyForcibly();
            throw new IOException("Phục hồi vượt quá thời gian 5 phút.");
        }

        String loi = Files.readString(tepLoi, StandardCharsets.UTF_8).trim();
        if (process.exitValue() != 0) {
            throw new IOException(
                    loi.isBlank() ? "MySQL trả về lỗi khi phục hồi." : loi);
        }

        LichSaoLuu banGhiPhucHoi = new LichSaoLuu(
                "PHUC_HOI-" + banSaoLuu.getTenTepSaoLuu(),
                tepSaoLuu.toString(),
                "THU_CONG",
                "THANH_CONG",
                taiKhoan.getMaTaiKhoan(),
                LocalDateTime.now(),
                "Phục hồi từ bản sao lưu mã " + maSaoLuu);
        entityManager.clear();
        lichSaoLuuRepository.save(banGhiPhucHoi);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException("Quá trình phục hồi bị gián đoạn.", e);
    } catch (IOException e) {
        throw new IllegalStateException(
                "Phục hồi thất bại: " + e.getMessage(), e);
    } finally {
        xoaTepNeuCo(tepLoi);
    }
    }
    private void ghiNhanThatBai(
            String tenTep, Path tepSaoLuu, Long maTaiKhoan, String ghiChu) {
        String ghiChuGioiHan = ghiChu.length() > 500
                ? ghiChu.substring(0, 500)
                : ghiChu;
        lichSaoLuuRepository.save(new LichSaoLuu(
                tenTep,
                tepSaoLuu.toString(),
                "THU_CONG",
                "THAT_BAI",
                maTaiKhoan,
                LocalDateTime.now(),
                ghiChuGioiHan));
    }

    private void xoaTepNeuCo(Path tep) {
        if (tep == null) {
            return;
        }
        try {
            Files.deleteIfExists(tep);
        } catch (IOException ignored) {
            // Không để lỗi xóa file tạm che mất lỗi sao lưu gốc.
        }
    }
}
