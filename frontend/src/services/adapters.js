// Translation between backend DTOs and the view models the UI components use.
// Keeping mapping here lets the screens stay stable while the API shape evolves.

function toList(value) {
  if (Array.isArray(value)) return value.map((item) => String(item).trim()).filter(Boolean)

  return String(value ?? '')
    .split(/[\n,]+/)
    .map((item) => item.trim())
    .filter(Boolean)
}

function eligibilityText(dto) {
  const parts = [`Minimum CGPA ${Number(dto.minimumCgpa).toFixed(2)}`]
  if (dto.eligibleDepartments?.length) {
    parts.push(`Departments: ${dto.eligibleDepartments.join(', ')}`)
  }
  if (dto.eligibilityCriteria?.length) {
    parts.push(...dto.eligibilityCriteria)
  }
  return parts.join(' · ')
}

export function toViewDrive(dto) {
  return {
    id: dto.id,
    company: dto.companyName,
    role: dto.role,
    description: dto.description,
    location: dto.location,
    package: dto.salaryPackage,
    applyBy: dto.applicationDeadline,
    minimumCgpa: dto.minimumCgpa,
    eligibleDepartments: dto.eligibleDepartments ?? [],
    eligibilityCriteria: dto.eligibilityCriteria ?? [],
    eligibility: eligibilityText(dto),
    confirmed: Boolean(dto.finalized),
    finalizedAt: dto.finalizedAt,
    applicantCount: dto.applicantCount ?? 0,
  }
}

export function toViewStudent(dto) {
  return {
    id: dto.id,
    fullName: dto.studentName,
    rollNumber: dto.studentId,
    email: dto.studentEmail,
    department: dto.department,
    cgpa: dto.cgpa,
    phone: dto.phone,
    resumeUrl: dto.resumeUrl,
    appliedAt: dto.appliedAt,
  }
}

export function toFinalizedStudent(dto) {
  return {
    id: dto.studentId ?? `${dto.studentName}-${dto.department}`,
    rollNumber: dto.studentId,
    fullName: dto.studentName,
    department: dto.department,
  }
}

export function toApplicationPayload(student) {
  return {
    studentName: student.fullName,
    studentEmail: student.email,
    studentId: student.rollNumber,
    department: student.department,
    cgpa: Number(student.cgpa),
    phone: student.phone,
    resumeUrl: student.resumeUrl,
  }
}

export function toDrivePayload(details) {
  return {
    companyName: details.company,
    role: details.role,
    description: details.description,
    location: details.location,
    salaryPackage: details.package,
    applicationDeadline: details.applyBy,
    minimumCgpa: Number(details.minimumCgpa),
    eligibleDepartments: toList(details.eligibleDepartments),
    eligibilityCriteria: toList(details.eligibilityCriteria),
  }
}
