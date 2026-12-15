# IAM and S3 policy examples (AWS-01)

Placeholders: `<bucket-name>`. The key prefix `media/` must match `APP_S3_KEY_PREFIX` in `backend.env`.
Nothing here has been applied to an AWS account. Step-by-step use: `docs/09-deployment/AWS_MANUAL_DEPLOYMENT_GUIDE.md` (AWS-05).

| File | Attach to | Purpose |
|---|---|---|
| `ec2-trust-policy.json` | IAM role `commerce-backend-ec2` (trust relationship) | Lets EC2 assume the role; used through an instance profile |
| `ec2-backend-media-policy.json` | Same role (inline or customer-managed policy) | The only AWS permissions the backend needs: put, get, delete objects under `media/products/`, and list that prefix for the orphan clean-up. No bucket-wide or account-wide rights, no `s3:*` |
| `s3-bucket-policy.json` | The media bucket (bucket policy) | Refuses any request not made over TLS |
| `s3-lifecycle.json` | The media bucket (lifecycle configuration) | Removes incomplete multipart uploads and old noncurrent versions (only if versioning is on) |

Optional, separate from the application's permissions:

- **Container logs to CloudWatch** (AWS-08): `ec2-cloudwatch-logs-policy.json` lets Docker's `awslogs` driver write to the one log group `/commerce/learning` (created by hand, with a retention period). If the CloudWatch agent is installed instead (host metrics such as disk and memory), attach the AWS managed policy `CloudWatchAgentServerPolicy`.
- **Session Manager** (shell access without SSH, AWS-03): AWS managed policy `AmazonSSMManagedInstanceCore`.
- **Private API documentation through Session Manager** (AWS-07.2), for the *developer's* identity, not the EC2 role:
  `developer-ssm-port-forwarding-policy.json` allows `ssm:StartSession` only on the one instance and only with the
  `AWS-StartPortForwardingSession` document (no shell document), and ending or resuming only the developer's own
  sessions. Replace `<account-id>`. That document lets the caller choose the remote port; to pin it to 8443, create a
  custom port-forwarding session document with a fixed port and name it here instead. Anyone who also holds a
  shell-capable permission (`AWS-StartSSHSession`, the default shell document, or administrator rights) can reach
  the listener anyway: the documentation login remains required.

Never attach `AdministratorAccess` (or `AmazonS3FullAccess`) to the EC2 role. Never create IAM user access keys for the
application; the backend finds the role's temporary credentials through the instance metadata service (IMDSv2).
Use the root user only to create an administrative IAM Identity Center user (or IAM user with MFA) during AWS-02.
