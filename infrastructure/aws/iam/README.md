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

Never attach `AdministratorAccess` (or `AmazonS3FullAccess`) to the EC2 role. Never create IAM user access keys for the
application; the backend finds the role's temporary credentials through the instance metadata service (IMDSv2).
Use the root user only to create an administrative IAM Identity Center user (or IAM user with MFA) during AWS-02.
