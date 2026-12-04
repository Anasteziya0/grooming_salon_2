package ru.mirea.grooming.dto;
import java.util.*;
public record BulkOperationResponse(List<UUID> succeeded, Map<UUID,String> failed) {}
