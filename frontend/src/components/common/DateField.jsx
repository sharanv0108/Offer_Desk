import { useEffect, useId, useLayoutEffect, useRef, useState } from 'react'

import {
  formatDate,
  formatMonthTitle,
  getMonthGrid,
  parseDate,
  todayDate,
} from '../../utils/date.js'

const WEEKDAYS = ['Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa', 'Su']
const PANEL_WIDTH = 296

function CalendarIcon() {
  return (
    <svg
      className="date-field-icon"
      width="18"
      height="18"
      viewBox="0 0 18 18"
      fill="none"
      aria-hidden="true"
    >
      <rect
        x="2.25"
        y="3.5"
        width="13.5"
        height="12.25"
        rx="2"
        stroke="currentColor"
        strokeWidth="1.5"
      />
      <path
        d="M2.25 7.25H15.75"
        stroke="currentColor"
        strokeWidth="1.5"
        strokeLinecap="round"
      />
      <path
        d="M6 2.25V4.75M12 2.25V4.75"
        stroke="currentColor"
        strokeWidth="1.5"
        strokeLinecap="round"
      />
    </svg>
  )
}

function getPanelStyle(trigger) {
  const rect = trigger.getBoundingClientRect()
  const gap = 8
  const estimatedHeight = 340
  const viewportHeight = window.innerHeight
  const openUp =
    rect.bottom + gap + estimatedHeight > viewportHeight &&
    rect.top > estimatedHeight + gap

  const width = Math.min(PANEL_WIDTH, window.innerWidth - 24)
  const left = Math.min(
    Math.max(12, rect.left),
    window.innerWidth - width - 12,
  )

  if (openUp) {
    return {
      position: 'fixed',
      inset: 'auto',
      margin: 0,
      left: `${left}px`,
      bottom: `${viewportHeight - rect.top + gap}px`,
      width: `${width}px`,
    }
  }

  return {
    position: 'fixed',
    inset: 'auto',
    margin: 0,
    left: `${left}px`,
    top: `${rect.bottom + gap}px`,
    width: `${width}px`,
  }
}

export default function DateField({
  id,
  name,
  defaultValue = '',
  min,
  disabled = false,
  required = false,
  placeholder = 'Select date',
  allowClear = true,
  ...rest
}) {
  const generatedId = useId()
  const controlId = id ?? generatedId
  const panelId = `${controlId}-panel`

  const triggerRef = useRef(null)
  const panelRef = useRef(null)
  const initial = parseDate(defaultValue) ? defaultValue : ''

  const [value, setValue] = useState(initial)
  const [open, setOpen] = useState(false)
  const [panelStyle, setPanelStyle] = useState({})

  const selected = parseDate(value)
  const today = todayDate()
  const seed = selected ?? parseDate(min) ?? new Date()

  const [viewYear, setViewYear] = useState(seed.getFullYear())
  const [viewMonth, setViewMonth] = useState(seed.getMonth())

  useLayoutEffect(() => {
    const panel = panelRef.current
    const trigger = triggerRef.current

    if (!panel || !trigger) return undefined

    function syncPosition() {
      setPanelStyle(getPanelStyle(trigger))
    }

    if (open) {
      syncPosition()

      if (
        typeof panel.showPopover === 'function' &&
        !panel.matches(':popover-open')
      ) {
        panel.showPopover()
      }
    } else if (
      typeof panel.hidePopover === 'function' &&
      panel.matches(':popover-open')
    ) {
      panel.hidePopover()
    }

    if (!open) return undefined

    window.addEventListener('resize', syncPosition)
    window.addEventListener('scroll', syncPosition, true)

    return () => {
      window.removeEventListener('resize', syncPosition)
      window.removeEventListener('scroll', syncPosition, true)
    }
  }, [open])

  useEffect(() => {
    if (!open) return undefined

    function handlePointerDown(event) {
      const target = event.target
      const inTrigger = triggerRef.current?.contains(target)
      const inPanel = panelRef.current?.contains(target)

      if (!inTrigger && !inPanel) {
        setOpen(false)
      }
    }

    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        event.preventDefault()
        event.stopPropagation()
        setOpen(false)
      }
    }

    // Defer so the opening click does not immediately close the panel.
    const timer = window.setTimeout(() => {
      document.addEventListener('pointerdown', handlePointerDown)
    }, 0)

    document.addEventListener('keydown', handleKeyDown, true)

    return () => {
      window.clearTimeout(timer)
      document.removeEventListener('pointerdown', handlePointerDown)
      document.removeEventListener('keydown', handleKeyDown, true)
    }
  }, [open])

  function openPicker() {
    if (disabled || !triggerRef.current) return

    const next = selected ?? parseDate(min) ?? new Date()
    setViewYear(next.getFullYear())
    setViewMonth(next.getMonth())
    setPanelStyle(getPanelStyle(triggerRef.current))
    setOpen(true)
  }

  function closePicker() {
    setOpen(false)
  }

  function shiftMonth(delta) {
    const next = new Date(viewYear, viewMonth + delta, 1)
    setViewYear(next.getFullYear())
    setViewMonth(next.getMonth())
  }

  function selectDay(nextValue) {
    if (min && nextValue < min) return

    setValue(nextValue)
    closePicker()
  }

  function clearValue(event) {
    event.preventDefault()
    event.stopPropagation()
    setValue('')
  }

  function selectToday() {
    const next = today

    if (min && next < min) return

    setValue(next)
    setViewYear(new Date().getFullYear())
    setViewMonth(new Date().getMonth())
    closePicker()
  }

  const display = selected ? formatDate(value) : ''
  const cells = getMonthGrid(viewYear, viewMonth)
  const todayDisabled = Boolean(min && today < min)

  return (
    <div className="date-field">
      <input type="hidden" name={name} value={value} required={required} />

      <button
        {...rest}
        ref={triggerRef}
        id={controlId}
        type="button"
        className={`date-field-trigger${value ? '' : ' is-empty'}`}
        disabled={disabled}
        aria-haspopup="dialog"
        aria-expanded={open}
        aria-controls={panelId}
        onClick={() => (open ? closePicker() : openPicker())}
      >
        <span>{display || placeholder}</span>
        <CalendarIcon />
      </button>

      <div
        ref={panelRef}
        id={panelId}
        className="date-picker"
        role="dialog"
        aria-label="Choose date"
        popover="manual"
        style={panelStyle}
      >
        <div className="date-picker-header">
          <p className="date-picker-title">
            {formatMonthTitle(viewYear, viewMonth)}
          </p>

          <div className="date-picker-nav">
            <button
              type="button"
              className="date-picker-nav-btn"
              aria-label="Previous month"
              onClick={() => shiftMonth(-1)}
            >
              ‹
            </button>
            <button
              type="button"
              className="date-picker-nav-btn"
              aria-label="Next month"
              onClick={() => shiftMonth(1)}
            >
              ›
            </button>
          </div>
        </div>

        <div className="date-picker-weekdays" aria-hidden="true">
          {WEEKDAYS.map((day) => (
            <span key={day}>{day}</span>
          ))}
        </div>

        <div className="date-picker-grid">
          {cells.map((cell) => {
            const isDisabled = Boolean(min && cell.value < min)
            const isSelected = cell.value === value
            const isToday = cell.value === today

            return (
              <button
                key={cell.key}
                type="button"
                className={[
                  'date-picker-day',
                  cell.inMonth ? '' : 'is-outside',
                  isSelected ? 'is-selected' : '',
                  isToday ? 'is-today' : '',
                ]
                  .filter(Boolean)
                  .join(' ')}
                disabled={isDisabled}
                aria-pressed={isSelected}
                onClick={() => selectDay(cell.value)}
              >
                {cell.day}
              </button>
            )
          })}
        </div>

        <div className="date-picker-footer">
          {allowClear ? (
            <button
              type="button"
              className="date-picker-action"
              disabled={!value}
              onClick={clearValue}
            >
              Clear
            </button>
          ) : (
            <span />
          )}

          <button
            type="button"
            className="date-picker-action"
            disabled={todayDisabled}
            onClick={selectToday}
          >
            Today
          </button>
        </div>
      </div>
    </div>
  )
}
