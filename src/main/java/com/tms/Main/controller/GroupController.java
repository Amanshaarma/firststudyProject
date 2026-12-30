package com.tms.Main.controller;

import com.tms.Main.Dto.GroupRequestDTO;
import com.tms.Main.Dto.GroupResponseDTO;
import com.tms.Main.Service.GroupService;
import com.tms.Main.response.ApiResponsePattern;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

	private final GroupService groupService;

	// D - depends on interface
	public GroupController(GroupService groupService) {
		this.groupService = groupService;
	}

	@PostMapping
	public ResponseEntity<ApiResponsePattern<GroupResponseDTO>> addGroup(@Valid @RequestBody GroupRequestDTO request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponsePattern.success(groupService.addGroup(request), "Group added successfully"));
	}

    @PutMapping("/{groupId}")
    public ResponseEntity<ApiResponsePattern<GroupResponseDTO>> updateGroup(@PathVariable(required = true) Long groupId,@Valid @RequestBody GroupRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponsePattern.success(groupService.updateGroup(request,groupId), "Group updaated successfully"));
    }

	@GetMapping("/{groupId}")
	public ResponseEntity<ApiResponsePattern<Map<String, Object>>> getGroupById(@PathVariable Long groupId,@RequestParam(required = false) List<String> select) {
		return ResponseEntity.ok(ApiResponsePattern.success(groupService.getGroupById(groupId,select)));
	}

	@GetMapping
	public ResponseEntity<ApiResponsePattern<Page<Map<String, Object>>>> getGroups(
			@RequestParam(required = true) Long companyId, @RequestParam(required = false) List<String> select,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(defaultValue = "false")  boolean all) {

		return ResponseEntity.ok(ApiResponsePattern.success(groupService.getGroups(companyId, select, page, size, all)));
	}

//	@GetMapping("/parent/{parentGroupId}")
//	public ResponseEntity<ApiResponsePattern<Page<GroupResponseDTO>>> getGroupsByParentId(
//			@PathVariable Long parentGroupId, @RequestParam(defaultValue = "0") int page,
//			@RequestParam(defaultValue = "20") int size) {
//		return ResponseEntity
//				.ok(ApiResponsePattern.success(groupService.getGroupsByParentId(parentGroupId, page, size)));
//	}

	@GetMapping("/type/{groupType}")
	public ResponseEntity<ApiResponsePattern<Page<GroupResponseDTO>>> getGroupsByType(@PathVariable String groupType,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(ApiResponsePattern.success(groupService.getGroupsByType(groupType, page, size)));
	}

	@GetMapping("/roots")
	public ResponseEntity<ApiResponsePattern<Page<GroupResponseDTO>>> getRootGroups(
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(ApiResponsePattern.success(groupService.getRootGroups(page, size)));
	}

	@DeleteMapping("/{groupId}")
	public ResponseEntity<ApiResponsePattern<String>> deleteGroup(@PathVariable Long groupId) {
		groupService.deleteGroup(groupId);
		return ResponseEntity.ok(ApiResponsePattern.success(null,"Group deleted successfully"));
	}

}
