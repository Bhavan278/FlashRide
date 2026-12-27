package com.alpha.FlashRide.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.alpha.FlashRide.Repository.UserrRepo;
import com.alpha.FlashRide.entity.Userr;

/**
 * Bootstraps a single administrator account when both FLASHRIDE_ADMIN_MOBILE
 * and FLASHRIDE_ADMIN_PASSWORD are provided via environment variables.
 * Contains no default or hardcoded credentials.
 */
@Component
public class DataInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	@Value("${flashride.admin.mobile:}")
	private String adminMobileEnv;

	@Value("${flashride.admin.password:}")
	private String adminPasswordEnv;

	@Autowired
	private UserrRepo userrRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		bootstrapEnvAdmin();
	}

	private void bootstrapEnvAdmin() {
		if (adminMobileEnv == null || adminMobileEnv.isBlank()
				|| adminPasswordEnv == null || adminPasswordEnv.isBlank()) {
			return;
		}
		String trimmedPassword = adminPasswordEnv.trim();
		if (trimmedPassword.length() < 8) {
			log.warn("FLASHRIDE_ADMIN_PASSWORD is shorter than 8 characters; skipping admin bootstrap.");
			return;
		}
		try {
			long mobile = Long.parseLong(adminMobileEnv.trim());
			if (!userrRepo.existsByMobno(mobile)) {
				Userr admin = new Userr(mobile, passwordEncoder.encode(trimmedPassword), "ADMIN");
				userrRepo.save(admin);
				log.info("Bootstrapped administrator account from environment configuration.");
			}
		} catch (NumberFormatException e) {
			log.warn("Invalid FLASHRIDE_ADMIN_MOBILE value; skipping admin bootstrap.");
		}
	}
}
