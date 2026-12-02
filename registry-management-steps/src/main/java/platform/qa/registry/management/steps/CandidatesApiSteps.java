/*
 * Copyright 2022 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package platform.qa.registry.management.steps;

import com.fasterxml.jackson.core.type.TypeReference;
import java.util.HashMap;
import java.util.List;
import org.apache.http.HttpStatus;
import platform.qa.entities.Service;
import platform.qa.registry.management.dto.request.CreateVersionCandidateRequest;
import platform.qa.registry.management.dto.response.ChangeInfoResponse;
import platform.qa.registry.management.dto.response.CreatedVersionResponse;
import platform.qa.registry.management.dto.response.ErrorBody;
import platform.qa.registry.management.dto.response.ValidationErrorResponse;
import platform.qa.registry.management.dto.response.VersionCandidateInfoRebaseResponse;
import platform.qa.registry.management.dto.response.VersionCandidateInfoResponse;
import platform.qa.registry.management.dto.response.VersionInfo;
import platform.qa.registry.management.dto.response.unsupported.UnsupportedCreateCandidateRequest;
import platform.qa.registry.management.enumeration.Urls;
import platform.qa.registry.management.steps.api.BaseStep;
import platform.qa.rest.client.impl.RestClientProxy;

public class CandidatesApiSteps extends BaseStep {

  public CandidatesApiSteps(Service service) {
    super(service);
  }

  public List<VersionInfo> getCandidatesList() {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            Urls.GET_VERSION_CANDIDATES.getUrl(),
            new HashMap<>(),
            new TypeReference<List<VersionInfo>>() {}.getType(),
            HttpStatus.SC_OK);
  }

  public ValidationErrorResponse getCandidatesListUnauthorized() {
    return new RestClientProxy(service)
        .negativeRequest()
        .get(
            Urls.GET_VERSION_CANDIDATES.getUrl(),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNAUTHORIZED);
  }

  public CreatedVersionResponse createVersionCandidate(CreateVersionCandidateRequest request) {
    return new RestClientProxy(service)
        .positiveRequest()
        .post(
            Urls.CREATE_VERSION_CANDIDATE.getUrl(),
            null,
            request,
            new TypeReference<CreatedVersionResponse>() {}.getType(),
            HttpStatus.SC_CREATED);
  }

  public ValidationErrorResponse createVersionCandidateUnsupported(
      UnsupportedCreateCandidateRequest request) {
    return new RestClientProxy(service)
        .positiveRequest()
        .post(
            Urls.CREATE_VERSION_CANDIDATE.getUrl(),
            null,
            request,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNPROCESSABLE_ENTITY);
  }

  public ValidationErrorResponse createVersionCandidateUnauthorized(
      CreateVersionCandidateRequest request) {
    return new RestClientProxy(service)
        .negativeRequest()
        .post(
            Urls.CREATE_VERSION_CANDIDATE.getUrl(),
            null,
            request,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNAUTHORIZED);
  }

  public VersionCandidateInfoResponse getVersionCandidateInfo(String id) {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            Urls.GET_VERSION_CANDIDATES_BY_ID.getUrl().replace(ID, id),
            null,
            new TypeReference<VersionCandidateInfoResponse>() {}.getType(),
            HttpStatus.SC_OK);
  }

  public VersionCandidateInfoRebaseResponse getVersionCandidateRebaseInfo(String id) {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            Urls.GET_VERSION_CANDIDATES_BY_ID.getUrl().replace(ID, id),
            null,
            new TypeReference<VersionCandidateInfoRebaseResponse>() {}.getType(),
            HttpStatus.SC_OK);
  }

  public ValidationErrorResponse getVersionCandidateInfoNotFound(String id) {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            Urls.GET_VERSION_CANDIDATES_BY_ID.getUrl().replace(ID, id),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_NOT_FOUND);
  }

  public ValidationErrorResponse getVersionCandidateInfoUnauthorized(String id) {
    return new RestClientProxy(service)
        .negativeRequest()
        .get(
            Urls.GET_VERSION_CANDIDATES_BY_ID.getUrl().replace(ID, id),
            null,
            new TypeReference<ValidationErrorResponse>() {}.getType(),
            HttpStatus.SC_UNAUTHORIZED);
  }

  public void submitChangeForVersionCandidate(String id) {
    new RestClientProxy(service)
        .positiveRequest()
        .post(
            Urls.SUBMIT_VERSION_CANDIDATE.getUrl().replace(ID, id),
            null,
            null,
            new TypeReference<Void>() {}.getType(),
            HttpStatus.SC_NO_CONTENT);
  }

  public void rebaseVersionCandidate(String id) {
    new RestClientProxy(service)
        .positiveRequest()
        .put(
            Urls.REBASE_VERSION_CANDIDATE.getUrl().replace(ID, id),
            null,
            "",
            new TypeReference<Void>() {}.getType(),
            HttpStatus.SC_OK,
            null);
  }

  public ErrorBody submitChangeForVersionCandidateMergeConflict(String id) {
    return new RestClientProxy(service)
        .positiveRequest()
        .post(
            Urls.SUBMIT_VERSION_CANDIDATE.getUrl().replace(ID, id),
            null,
            null,
            new TypeReference<ErrorBody>() {}.getType(),
            HttpStatus.SC_CONFLICT);
  }

  public void declineVersionCandidate(String id) {
    new RestClientProxy(service)
        .positiveRequest()
        .post(
            Urls.DECLINE_VERSION_CANDIDATE.getUrl().replace(ID, id),
            null,
            null,
            new TypeReference<Void>() {}.getType(),
            HttpStatus.SC_OK);
  }

  public ChangeInfoResponse getChanges(String id) {
    return new RestClientProxy(service)
        .positiveRequest()
        .get(
            Urls.GET_CHANGES_VERSION_CANDIDATE.getUrl().replace(ID, id),
            null,
            new TypeReference<ChangeInfoResponse>() {}.getType(),
            HttpStatus.SC_OK);
  }
}
