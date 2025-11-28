package com.techeazy.rms.controller;

import com.techeazy.dms.entity.Response;
import com.techeazy.rms.service.GoogleDriveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

@RestController
@RequestMapping("/rms/api/drive")
@RequiredArgsConstructor
@Slf4j
public class RmsGoogleDriveController {

	private final GoogleDriveService googleDriveService;

	@GetMapping("/getAllfiles")
	public ResponseEntity<Response> getFiles(@RequestParam(name = "objectType", required = false) String objectType,
                                             @RequestParam(name = "shared", required = false) Boolean shared) {
		log.info("getFiles Controller has started ::: {} ", new Date());
		Response response = this.googleDriveService.getAllFiles(shared, objectType);
		log.info("getFiles Controller has ended ::: {} ", new Date());
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@GetMapping("/getAllFilesInFolderById")
	public ResponseEntity<Response> getFilesInFolderById(@RequestParam("folderId") String folderId) {
		log.info("getFilesInFolderById Controller has started ::: {} ", new Date());
		Response response = this.googleDriveService.getAllFilesInFolderById(folderId);
		log.info("getFilesInFolderById Controller has ended ::: {} ", new Date());
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@PostMapping("/downloadAllFiles")
	public ResponseEntity<Response> downloadFile(@RequestParam("file") MultipartFile file) {
		log.info("downloadFile Controller has started ::: {} ", new Date());
		Response response = this.googleDriveService.downloadFile(file);
		log.info("downloadFile Controller has ended ::: {} ", new Date());
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

}
